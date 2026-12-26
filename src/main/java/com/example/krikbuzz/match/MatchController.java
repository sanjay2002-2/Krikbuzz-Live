package com.example.krikbuzz.match;

import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/matches")
public class MatchController {
    private final BallRepository balls;

    MatchController(BallRepository balls) { this.balls = balls; }

    @GetMapping
    public List<Map<String, Object>> matches() {
        long lastSeq = balls.findTopByMatchIdOrderBySeqDesc(Simulator.MATCH_ID).map(b -> b.seq).orElse(0L);
        return List.of(Map.of("id", Simulator.MATCH_ID, "name", "Kolkata Comets vs Mumbai Mariners",
                "status", "live", "lastSeq", lastSeq));
    }

    @GetMapping("/{id}/balls")
    public Map<String, Object> balls(@PathVariable String id, @RequestParam(defaultValue = "0") long since) {
        if (!Simulator.MATCH_ID.equals(id)) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No such match");
        return Map.of("balls", balls.findByMatchIdAndSeqGreaterThanOrderBySeq(id, since)
                .stream().map(BallMessage::of).toList());
    }
}
