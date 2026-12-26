package com.example.krikbuzz.match;

import com.example.krikbuzz.ai.Llm;
import java.util.concurrent.*;
import org.springframework.stereotype.Component;

/** Adds one line to every ball on a background thread, so the live feed never waits for the AI. */
@Component
public class Commentator {
    record Line(String type, long seq, String text) {}

    private final Llm llm;
    private final BallRepository balls;
    private final LiveHub hub;
    private final ThreadPoolExecutor worker = new ThreadPoolExecutor(1, 1, 0, TimeUnit.SECONDS,
            new ArrayBlockingQueue<>(3));
    private volatile long pausedUntil;

    Commentator(Llm llm, BallRepository balls, LiveHub hub) {
        this.llm = llm;
        this.balls = balls;
        this.hub = hub;
    }

    void comment(Ball b) {
        try {
            worker.execute(() -> publish(b, generate(b)));
        } catch (RejectedExecutionException busy) {
            publish(b, template(b));
        }
    }

    private String generate(Ball b) {
        if (System.currentTimeMillis() < pausedUntil) return template(b);
        String line = llm.chat("Write one short, lively cricket commentary line from this data only. "
                + "Do not use any numbers or statistics.",
                "bowler=" + b.bowler + ", batter=" + b.batter + ", result=" + result(b));
        if (line == null) {
            pausedUntil = System.currentTimeMillis() + 30_000; // save quota for chat and questions
            return template(b);
        }
        return line.length() > 200 || line.matches("(?s).*\\d.*") ? template(b) : line;
    }

    private static String result(Ball b) {
        if (b.wicket) return "wicket";
        if (b.extra != null) return b.extra;
        return switch (b.batRuns) {
            case 0 -> "dot ball";
            case 1 -> "single";
            case 4 -> "boundary four";
            case 6 -> "huge six";
            default -> "runs between the wickets";
        };
    }

    private static String template(Ball b) { return b.bowler + " to " + b.batter + ": " + result(b) + "."; }

    private void publish(Ball b, String text) {
        b.commentary = text;
        balls.save(b);
        hub.broadcast(new Line("commentary", b.seq, text));
    }
}
