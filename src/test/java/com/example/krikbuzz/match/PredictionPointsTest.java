package com.example.krikbuzz.match;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class PredictionPointsTest {
    @Test
    void exactNextAndMiss() {
        assertEquals(10, PredictionService.points("6-10", 8));
        assertEquals(3, PredictionService.points("0-5", 8));
        assertEquals(0, PredictionService.points("0-5", 14));
    }
}
