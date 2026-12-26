package com.example.krikbuzz.match;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class RateLimiterTest {
    @Test
    void sixthMessageInTenSecondsIsRejected() {
        RateLimiter limiter = new RateLimiter();
        for (int i = 0; i < 5; i++) assertTrue(limiter.allow(1L, 0));
        assertFalse(limiter.allow(1L, 9_999));
        assertTrue(limiter.allow(1L, 10_000));
    }
}
