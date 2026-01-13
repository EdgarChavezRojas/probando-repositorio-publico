package org.example.apprrhh.auth.adapters.out.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import java.io.IOException;
import java.time.Duration;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Filtro simple de Rate Limiting usando Redis o memoria local
 * Se activa solo cuando security.rate-limit.enabled=true
 * Redis es completamente opcional - funciona sin él
 */
@Slf4j
@Component
@ConditionalOnProperty(name = "security.rate-limit.enabled", havingValue = "true")
public class SimpleRateLimitingFilter extends OncePerRequestFilter {

    // Redis es opcional - puede ser null
    private final RedisTemplate<String, String> redisTemplate;


    private final ConcurrentHashMap<String, AtomicInteger> inMemoryCounters = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<String, AtomicLong> inMemoryTimestamps = new ConcurrentHashMap<>();
    private boolean redisAvailable = false;
    private boolean redisWarningLogged = false;

    @Value("${security.rate-limit.auth.max-attempts:5}")
    private int authMaxAttempts;

    @Value("${security.rate-limit.auth.window-minutes:1}")
    private int authWindowMinutes;

    @Value("${security.rate-limit.api.max-requests:100}")
    private int apiMaxRequests;

    @Value("${security.rate-limit.api.window-minutes:1}")
    private int apiWindowMinutes;

    // Constructor que acepta RedisTemplate opcional
    public SimpleRateLimitingFilter(@Autowired(required = false) RedisTemplate<String, String> redisTemplate) {
        this.redisTemplate = redisTemplate;
        initializeRedisConnection();
    }

    private void initializeRedisConnection() {
        if (redisTemplate != null) {
            try {
                // Probar conexión a Redis
                redisTemplate.hasKey("rate_limit_test");
                this.redisAvailable = true;
                log.info("✅ Rate limiting habilitado con Redis");
            } catch (Exception e) {
                logRedisFallback(e);
                this.redisAvailable = false;
            }
        } else {
            log.info("✅ Rate limiting habilitado con memoria local (Redis no configurado)");
            this.redisAvailable = false;
        }
    }

    @Override
    protected void doFilterInternal(@NotNull HttpServletRequest request, @NotNull HttpServletResponse response,
                                   @NotNull FilterChain filterChain) throws ServletException, IOException {

        String endpoint = request.getRequestURI();
        String clientIP = getClientIdentifier(request);

        try {
            // Aplicar rate limiting más estricto en endpoints sensibles
            if (isAuthEndpoint(endpoint)) {
                if (checkRateLimit(clientIP, "auth", authMaxAttempts, authWindowMinutes)) {
                    sendRateLimitResponse(response, "auth", authWindowMinutes * 60);
                    return;
                }
            } else if (isApiEndpoint(endpoint) && checkRateLimit(clientIP, "api", apiMaxRequests, apiWindowMinutes)) {
                    sendRateLimitResponse(response, "api", apiWindowMinutes * 60);
                    return;
                }

        } catch (Exception e) {
            log.error("Error en rate limiting para IP {}: {}", clientIP, e.getMessage());
            // En caso de error, permitir la request (fail-open)
        }

        filterChain.doFilter(request, response);
    }

    private boolean isAuthEndpoint(String endpoint) {
        return endpoint.startsWith("/api/auth/") ||
               endpoint.startsWith("/oauth2/") ||
               endpoint.startsWith("/login/oauth2/");
    }

    private boolean isApiEndpoint(String endpoint) {
        return endpoint.startsWith("/api/");
    }

    private boolean checkRateLimit(String clientIP, String type, int maxRequests, int windowMinutes) {
        try {
            // Intentar usar Redis primero
            if (redisAvailable && redisTemplate != null) {
                return checkRateLimitRedis(clientIP, type, maxRequests, windowMinutes);
            } else {
                return checkRateLimitInMemory(clientIP, type, maxRequests, windowMinutes);
            }
        } catch (Exception e) {
            logRedisFallback(e);
            redisAvailable = false;
            return checkRateLimitInMemory(clientIP, type, maxRequests, windowMinutes);
        }
    }

    private boolean checkRateLimitRedis(String clientIP, String type, int maxRequests, int windowMinutes) {
        String key = String.format("rate_limit:%s:%s", type, clientIP);

        // Incrementar contador
        Long currentCount = redisTemplate.opsForValue().increment(key);

        // Si es la primera request, establecer TTL
        if (currentCount != null && currentCount == 1) {
            redisTemplate.expire(key, Duration.ofMinutes(windowMinutes));
        }

        boolean rateLimitExceeded = currentCount != null && currentCount > maxRequests;

        if (rateLimitExceeded) {
            log.warn("Rate limit excedido (Redis) - IP: {}, Tipo: {}, Count: {}/{}",
                    clientIP, type, currentCount, maxRequests);
        }

        return rateLimitExceeded;
    }

    private boolean checkRateLimitInMemory(String clientIP, String type, int maxRequests, int windowMinutes) {
        String key = String.format("%s:%s", type, clientIP);
        long windowMs = windowMinutes * 60L * 1000L;
        long now = System.currentTimeMillis();

        // Obtener o crear contador
        AtomicInteger counter = inMemoryCounters.computeIfAbsent(key, k -> new AtomicInteger(0));
        AtomicLong timestamp = inMemoryTimestamps.computeIfAbsent(key, k -> new AtomicLong(now));

        // Verificar si la ventana ha expirado
        if (now - timestamp.get() > windowMs) {
            counter.set(1);
            timestamp.set(now);
            return false;
        }

        // Incrementar y verificar límite
        int currentCount = counter.incrementAndGet();
        boolean rateLimitExceeded = currentCount > maxRequests;

        if (rateLimitExceeded) {
            log.warn("Rate limit excedido (memoria) - IP: {}, Tipo: {}, Count: {}/{}",
                    clientIP, type, currentCount, maxRequests);
        }

        return rateLimitExceeded;
    }

    private void sendRateLimitResponse(HttpServletResponse response, String type, int retryAfterSeconds)
            throws IOException {
        response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
        response.setContentType("application/json");
        response.setHeader("Retry-After", String.valueOf(retryAfterSeconds));
        response.setHeader("X-RateLimit-Type", type);

        String message;
        if ("auth".equals(type)) {
            message = """
                Demasiados intentos de autenticación. Intente nuevamente en %d minuto(s).
                """.formatted(retryAfterSeconds / 60);
        } else {
            message = """
                Límite de solicitudes excedido. Intente nuevamente en %d minuto(s).
                """.formatted(retryAfterSeconds / 60);
        }

        String jsonResponse = String.format("""
            {
                "error": "too_many_requests",
                "message": "%s",
                "retry_after": %d,
                "type": "%s"
            }
            """, message, retryAfterSeconds, type);

        response.getWriter().write(jsonResponse);
    }

    private String getClientIdentifier(HttpServletRequest request) {
        // Prioridad a X-Forwarded-For para detectar IP real detrás de proxy
        String xForwardedFor = request.getHeader("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.trim().isEmpty()) {
            return xForwardedFor.split(",")[0].trim();
        }

        String xRealIp = request.getHeader("X-Real-IP");
        if (xRealIp != null && !xRealIp.trim().isEmpty()) {
            return xRealIp;
        }

        return request.getRemoteAddr();
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getRequestURI();
        // No aplicar rate limiting a endpoints de health y actuator básicos
        return path.equals("/actuator/health") ||
               path.equals("/actuator/info") ||
               path.startsWith("/swagger-ui/") ||
               path.startsWith("/v3/api-docs");
    }

    private void logRedisFallback(Exception e) {
        if (!redisWarningLogged) {
            log.warn("⚠️ Redis no disponible, usando fallback en memoria: {}", e.getMessage());
            redisWarningLogged = true;
        }
    }
}
