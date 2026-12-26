package com.example.krikbuzz.match;

import java.util.concurrent.ThreadLocalRandom;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;

/** Bowls one ball every 2 seconds, forever. State comes from the last stored ball, so restarts are safe. */
@Configuration
@EnableScheduling
public class Simulator {
    static final String MATCH_ID = "demo";

    private final BallRepository balls;
    private final LiveHub hub;

    private final PredictionService predictions;
    private final Commentator commentator;

    Simulator(BallRepository balls, LiveHub hub, PredictionService predictions, Commentator commentator) {
        this.commentator = commentator;
        this.balls = balls;
        this.hub = hub;
        this.predictions = predictions;
    }

    @Scheduled(fixedRate = 2000)
    void bowl() {
        Ball last = balls.findTopByMatchIdOrderBySeqDesc(MATCH_ID).orElse(null);
        Ball b = next(last);
        synchronized (PredictionService.LOCK) {
            balls.save(b);              // store first
        }
        predictions.settle(b);
        hub.publish(BallMessage.of(b)); // then broadcast
        commentator.comment(b);
    }

    static Ball next(Ball last) {
        var random = ThreadLocalRandom.current();
        boolean chased = last != null && last.target != null && last.totalRuns >= last.target;
        boolean fresh = last == null || chased || last.score().inningsOver();

        Ball b = new Ball();
        b.matchId = MATCH_ID;
        b.seq = last == null ? 1 : last.seq + 1;
        b.innings = fresh ? (last != null && last.innings == 1 ? 2 : 1) : last.innings;
        b.cycle = last == null ? 0 : last.cycle + (fresh && last.innings == 2 ? 1 : 0);
        b.target = fresh ? (b.innings == 2 ? last.totalRuns + 1 : null) : last.target;

        Score before = fresh ? Score.ZERO : last.score();
        int striker = fresh ? 0 : last.strikerIdx;
        int other = fresh ? 1 : last.nonStrikerIdx;

        b.overNo = before.legalBalls() / 6;
        b.ballNo = !fresh && last.overNo == b.overNo ? last.ballNo + 1 : 1;
        b.batter = Teams.batter(b.innings, striker);
        b.bowler = Teams.bowler(b.innings, b.overNo);

        int roll = random.nextInt(100);
        b.extra = roll < 4 ? "WIDE" : roll < 6 ? "NOBALL" : null;
        b.wicket = b.extra == null && roll >= 95;
        int[] outcomes = {0, 0, 0, 1, 1, 1, 1, 2, 2, 3, 4, 4, 6};
        b.batRuns = b.wicket || "WIDE".equals(b.extra) ? 0 : outcomes[random.nextInt(outcomes.length)];
        b.runs = b.batRuns + (b.extra == null ? 0 : 1);

        Score after = before.add(b.runs, b.extra, b.wicket);
        b.totalRuns = after.runs();
        b.wickets = after.wickets();
        b.legalBalls = after.legalBalls();

        if (b.wicket && after.wickets() < 10) striker = after.wickets() + 1;
        boolean overEnded = b.extra == null && after.legalBalls() % 6 == 0;
        if ((b.batRuns % 2 == 1) ^ overEnded) {
            int t = striker; striker = other; other = t;
        }
        b.strikerIdx = striker;
        b.nonStrikerIdx = other;
        return b;
    }
}
