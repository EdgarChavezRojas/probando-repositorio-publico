package org.example.apprrhh.notificacion.infrastructure;

import lombok.Getter;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
@Getter
public class RateLimit {
    private int count = 0;
    private LocalDateTime lastReset = LocalDateTime.now();
    private final int maxRequestsPerHour;

    public RateLimit(int maxRequestsPerHour) {
        this.maxRequestsPerHour = maxRequestsPerHour;
    }

    public synchronized boolean tryConsume() {
        LocalDateTime now = LocalDateTime.now();
        resetIfNeeded(now);

        if (count < maxRequestsPerHour) {
            count++;
            return true;
        }
        return false;
    }

    public synchronized int getRemaining() {
        LocalDateTime now = LocalDateTime.now();
        resetIfNeeded(now);
        return Math.max(0, maxRequestsPerHour - count);
    }

    private void resetIfNeeded(LocalDateTime now) {
        if (ChronoUnit.HOURS.between(lastReset, now) >= 1) {
            count = 0;
            lastReset = now;
        }
    }
}
