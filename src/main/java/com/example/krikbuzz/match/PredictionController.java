package com.example.krikbuzz.match;

import java.security.Principal;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/matches/{id}")
public class PredictionController {
    record Request(Integer innings, Integer over, String bucket) {}

    private final PredictionService service;
    private final PredictionRepository predictions;

    PredictionController(PredictionService service, PredictionRepository predictions) {
        this.service = service;
        this.predictions = predictions;
    }

    @PostMapping("/predictions")
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, String> predict(@PathVariable String id, @RequestBody Request r, Principal user) {
        check(id);
        if (r.innings() == null || r.over() == null || r.bucket() == null)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "innings, over and bucket are required");
        service.predict(Long.valueOf(user.getName()), r.innings(), r.over(), r.bucket());
        return Map.of("status", "saved");
    }

    @GetMapping("/predictions/open")
    public PredictionService.Open open(@PathVariable String id) {
        check(id);
        return service.open();
    }

    @GetMapping("/leaderboard")
    public Map<String, Object> leaderboard(@PathVariable String id) {
        check(id);
        return Map.of("leaderboard", predictions.leaderboard());
    }

    private void check(String id) {
        if (!Simulator.MATCH_ID.equals(id)) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No such match");
    }
}
