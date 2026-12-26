package com.example.krikbuzz.match;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.LinkedBlockingQueue;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.*;
import org.springframework.web.socket.handler.TextWebSocketHandler;
import org.springframework.web.util.UriComponentsBuilder;
import tools.jackson.databind.ObjectMapper;

/**
 * Each client has its own queue and writer thread, so one slow phone never delays the others.
 * A client joins the live list BEFORE its replay is read, so no ball can fall in between.
 */
@Component
public class LiveHub extends TextWebSocketHandler {
    private final Map<String, Client> clients = new ConcurrentHashMap<>();
    private final BallRepository balls;
    private final ObjectMapper json;

    LiveHub(BallRepository balls, ObjectMapper json) { this.balls = balls; this.json = json; }

    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws IOException {
        var query = UriComponentsBuilder.fromUri(session.getUri()).build().getQueryParams();
        if (!Simulator.MATCH_ID.equals(query.getFirst("matchId"))) {
            session.close(CloseStatus.BAD_DATA);
            return;
        }
        long since = 0;
        try { since = Long.parseLong(query.getFirst("since")); } catch (NumberFormatException ignored) { }

        Client client = new Client(session, since);
        clients.put(session.getId(), client);
        client.thread.start();
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        Client c = clients.remove(session.getId());
        if (c != null) c.thread.interrupt();
    }

    void publish(BallMessage ball) { broadcast(ball); }

    void broadcast(Object ball) {
        clients.values().forEach(c -> {
            if (!c.queue.offer(ball)) c.close(); // too far behind: it can reconnect and replay
        });
    }

    private class Client {
        final WebSocketSession session;
        final LinkedBlockingQueue<Object> queue = new LinkedBlockingQueue<>(500);
        final Thread thread = Thread.ofVirtual().unstarted(this::run);
        long lastSent;

        Client(WebSocketSession session, long since) { this.session = session; this.lastSent = since; }

        void run() {
            try {
                List<Ball> missed = balls.findByMatchIdAndSeqGreaterThanOrderBySeq(Simulator.MATCH_ID, lastSent);
                for (Ball b : missed) send(BallMessage.of(b));
                while (true) send(queue.take());
            } catch (InterruptedException e) {
                // client left
            } catch (Exception e) {
                close();
            }
        }

        void send(Object message) throws IOException {
            if (message instanceof BallMessage b) {
                if (b.seq() <= lastSent) return; // already sent during replay
                lastSent = b.seq();
            }
            session.sendMessage(new TextMessage(json.writeValueAsString(message)));
        }

        void close() {
            try { session.close(); } catch (IOException ignored) { }
        }
    }
}
