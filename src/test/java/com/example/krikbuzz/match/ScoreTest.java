package com.example.krikbuzz.match;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class ScoreTest {
    @Test
    void extrasAddRunsButNotBalls() {
        Score s = Score.ZERO.add(1, "WIDE", false).add(4, null, false);
        assertEquals(5, s.runs());
        assertEquals("0.1", s.overs());
    }

    @Test
    void inningsEndsAtTenWickets() {
        assertTrue(new Score(80, 10, 50).inningsOver());
    }
}
