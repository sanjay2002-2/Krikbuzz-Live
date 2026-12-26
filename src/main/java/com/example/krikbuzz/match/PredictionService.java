package com.example.krikbuzz.match;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class PredictionService {
    /** Shared with the simulator so an over cannot start while a prediction is being saved. */
    static final Object LOCK = new Object();
    static final List<String> BUCKETS = List.of("0-5", "6-10", "11+");

    record Open(int cycle, int innings, int over) {}

    private final BallRepository balls;
    private final PredictionRepository predictions;

    PredictionService(BallRepository balls, PredictionRepository predictions) {
        this.balls = balls;
        this.predictions = predictions;
    }

    /** The only over that can be predicted: the next one that has not started. */
    Open open() {
        Ball last = balls.findTopByMatchIdOrderBySeqDesc(Simulator.MATCH_ID).orElse(null);
        if (last == null) return new Open(0, 1, 0);
        boolean chased = last.target != null && last.totalRuns >= last.target;
        boolean inningsDone = chased || last.score().inningsOver();
        if (!inningsDone && last.overNo < 19) return new Open(last.cycle, last.innings, last.overNo + 1);
        // last over or innings finished: the next over is the first of the following innings
        return last.innings == 1 ? new Open(last.cycle, 2, 0) : new Open(last.cycle + 1, 1, 0);
    }

    void predict(Long userId, int innings, int over, String bucket) {
        if (!BUCKETS.contains(bucket))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Bucket must be 0-5, 6-10 or 11+");
        synchronized (LOCK) {
            Open o = open();
            if (innings != o.innings() || over != o.over())
                throw new ResponseStatusException(HttpStatus.CONFLICT, "That over is not open");
            if (predictions.existsByUserIdAndCycleAndInningsAndOverNo(userId, o.cycle(), innings, over))
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Already predicted");
            Prediction p = new Prediction();
            p.userId = userId;
            p.cycle = o.cycle();
            p.innings = innings;
            p.overNo = over;
            p.bucket = bucket;
            predictions.save(p);
        }
    }

    static int points(String guess, int runs) {
        int actual = runs <= 5 ? 0 : runs <= 10 ? 1 : 2;
        int gap = Math.abs(BUCKETS.indexOf(guess) - actual);
        return gap == 0 ? 10 : gap == 1 ? 3 : 0;
    }

    /** Scores the over that this ball has just finished. */
    void settle(Ball b) {
        boolean overDone = (b.extra == null && b.legalBalls % 6 == 0) || b.score().inningsOver()
                || (b.target != null && b.totalRuns >= b.target);
        if (!overDone) return;
        int runs = balls.findByMatchIdAndCycleAndInningsAndOverNo(b.matchId, b.cycle, b.innings, b.overNo)
                .stream().mapToInt(x -> x.runs).sum();
        var list = predictions.findByCycleAndInningsAndOverNo(b.cycle, b.innings, b.overNo);
        list.forEach(p -> p.points = points(p.bucket, runs));
        predictions.saveAll(list);
    }
}
