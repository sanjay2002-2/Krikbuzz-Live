package com.example.krikbuzz.match;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/** Sliding window: at most 5 messages per user in any 10 seconds. */
class RateLimiter {
    private final Map<Long, Deque<Long>> sent = new ConcurrentHashMap<>();

    boolean allow(Long user, long now) {
        Deque<Long> times = sent.computeIfAbsent(user, u -> new ArrayDeque<>());
        synchronized (times) {
            while (!times.isEmpty() && now - times.peekFirst() >= 10_000) times.pollFirst();
            if (times.size() >= 5) return false;
            times.addLast(now);
            return true;
        }
    }
}
