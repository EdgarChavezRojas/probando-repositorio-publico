package org.example.apprrhh.notificacion.infrastructure;

import lombok.Getter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Map;

@Configuration
public class RateLimitingConfig {

    @Bean
    public RateLimitingService rateLimitingService() {
        return new RateLimitingService();
    }

    public static class RateLimitingService {
        private final Map<Long, RateLimit> userLimits = new ConcurrentHashMap<>();
        private final Map<String, RateLimit> ipLimits = new ConcurrentHashMap<>();

        public RateLimitingService() {
            ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(1);
            scheduler.scheduleAtFixedRate(this::cleanupExpiredLimits, 1, 1, TimeUnit.HOURS);
        }

        public boolean isAllowedForUser(Long userId) {
            return userLimits.computeIfAbsent(userId, k -> new RateLimit(50)).tryConsume();
        }

        public boolean isAllowedForIp(String ip) {
            return ipLimits.computeIfAbsent(ip, k -> new RateLimit(100)).tryConsume();
        }

        public int getRemainingForUser(Long userId) {
            RateLimit limit = userLimits.get(userId);
            return limit != null ? limit.getRemaining() : 50;
        }

        public int getRemainingForIp(String ip) {
            RateLimit limit = ipLimits.get(ip);
            return limit != null ? limit.getRemaining() : 100;
        }

        private void cleanupExpiredLimits() {
            LocalDateTime oneHourAgo = LocalDateTime.now().minusHours(1);
            userLimits.entrySet().removeIf(entry -> entry.getValue().getLastReset().isBefore(oneHourAgo));
            ipLimits.entrySet().removeIf(entry -> entry.getValue().getLastReset().isBefore(oneHourAgo));
        }
    }

    private static class RateLimit {
        private int count = 0;
        @Getter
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
}
