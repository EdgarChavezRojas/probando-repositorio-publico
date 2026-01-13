package org.example.apprrhh.notificacion.application;

import org.example.apprrhh.notificacion.infrastructure.RateLimit;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

@Service
public class RateLimitingService {
    private static final int USER_LIMIT = 50;
    private static final int IP_LIMIT = 100;
    private final Map<Long, RateLimit> userLimits = new ConcurrentHashMap<>();
    private final Map<String, RateLimit> ipLimits = new ConcurrentHashMap<>();
    private final ScheduledExecutorService scheduler;

    public RateLimitingService() {
        scheduler = Executors.newScheduledThreadPool(1);
        scheduler.scheduleAtFixedRate(this::cleanupExpiredLimits, 1, 1, TimeUnit.HOURS);
        // Cerrar el scheduler al apagar la JVM para evitar fugas de recursos
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            scheduler.shutdown();
            try {
                if (!scheduler.awaitTermination(5, TimeUnit.SECONDS)) {
                    scheduler.shutdownNow();
                }
            } catch (InterruptedException e) {
                scheduler.shutdownNow();
                Thread.currentThread().interrupt();
            }
        }));
    }

    public boolean isAllowedForUser(Long userId) {
        return userLimits.computeIfAbsent(userId, uId -> new RateLimit(USER_LIMIT)).tryConsume();
    }

    public boolean isAllowedForIp(String ip) {
        return ipLimits.computeIfAbsent(ip, i -> new RateLimit(IP_LIMIT)).tryConsume();
    }

    public boolean isRateLimitExceededForUser(Long userId) {
        return !isAllowedForUser(userId);
    }

    public boolean isRateLimitExceededForIp(String ip) {
        return !isAllowedForIp(ip);
    }

    public int getRemainingForUser(Long userId) {
        RateLimit limit = userLimits.get(userId);
        return limit != null ? limit.getRemaining() : USER_LIMIT;
    }

    public int getRemainingForIp(String ip) {
        RateLimit limit = ipLimits.get(ip);
        return limit != null ? limit.getRemaining() : IP_LIMIT;
    }

    private void cleanupExpiredLimits() {
        LocalDateTime oneHourAgo = LocalDateTime.now().minusHours(1);
        userLimits.entrySet().removeIf(entry -> entry.getValue().getLastReset().isBefore(oneHourAgo));
        ipLimits.entrySet().removeIf(entry -> entry.getValue().getLastReset().isBefore(oneHourAgo));
    }

}
