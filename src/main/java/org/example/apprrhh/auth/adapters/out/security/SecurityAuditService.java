package org.example.apprrhh.auth.adapters.out.security;

import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.security.authentication.event.AuthenticationFailureBadCredentialsEvent;
import org.springframework.security.authentication.event.AuthenticationSuccessEvent;
import org.springframework.security.authorization.event.AuthorizationDeniedEvent;
import org.springframework.stereotype.Component;
import java.time.Instant;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

@Slf4j
@Component
public class SecurityAuditService {

    // Tracking de intentos fallidos por IP
    private final ConcurrentHashMap<String, AtomicInteger> failedAttempts = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<String, Instant> lastFailedAttempt = new ConcurrentHashMap<>();

    @EventListener
    public void handleAuthenticationSuccess(AuthenticationSuccessEvent event) {
        String username = event.getAuthentication().getName();
        String details = event.getAuthentication().getDetails() != null ?
            event.getAuthentication().getDetails().toString() : "N/A";

        log.info("SECURITY_AUDIT: Autenticación exitosa - Usuario: {}, Detalles: {}",
                username, details);

        // Resetear contador de intentos fallidos para este usuario
        resetFailedAttempts(getClientIP(details));
    }

    @EventListener
    public void handleAuthenticationFailure(AuthenticationFailureBadCredentialsEvent event) {
        String username = event.getAuthentication().getName();
        String details = event.getAuthentication().getDetails() != null ?
            event.getAuthentication().getDetails().toString() : "N/A";
        String clientIP = getClientIP(details);

        log.warn("SECURITY_AUDIT: Intento de autenticación fallido - Usuario: {}, IP: {}, Razón: {}",
                username, clientIP, event.getException().getMessage());

        // Incrementar contador de intentos fallidos
        AtomicInteger attempts = failedAttempts.computeIfAbsent(clientIP, k -> new AtomicInteger(0));
        int currentAttempts = attempts.incrementAndGet();
        lastFailedAttempt.put(clientIP, Instant.now());

        if (currentAttempts >= 5) {
            log.error("SECURITY_ALERT: IP {} ha excedido el límite de intentos fallidos ({}). " +
                     "Considerar bloqueo temporal.", clientIP, currentAttempts);
        }
    }

    @EventListener
    public void handleAuthorizationDenied(AuthorizationDeniedEvent<?> event) {
        String username = "anonymous";
        try {
            if (event.getAuthentication() != null && event.getAuthentication().get() != null) {
                username = event.getAuthentication().get().getName();
            }
        } catch (Exception e) {
            log.debug("No se pudo obtener el username del evento de autorización: {}", e.getMessage());
        }

        String resource = event.getAuthorizationDecision() != null ?
            event.getAuthorizationDecision().toString() : "unknown";

        log.warn("SECURITY_AUDIT: Acceso denegado - Usuario: {}, Recurso: {}",
                username, resource);
    }

    public void logSuspiciousActivity(String activity, String username, String clientIP) {
        log.warn("SECURITY_ALERT: Actividad sospechosa detectada - Actividad: {}, Usuario: {}, IP: {}",
                activity, username, clientIP);
    }

    public void logPrivilegedOperation(String operation, String username, String targetResource) {
        log.info("SECURITY_AUDIT: Operación privilegiada - Operación: {}, Usuario: {}, Recurso: {}",
                operation, username, targetResource);
    }

    public boolean isIPBlocked(String clientIP) {
        AtomicInteger attempts = failedAttempts.get(clientIP);
        if (attempts == null) {
            return false;
        }

        Instant lastAttempt = lastFailedAttempt.get(clientIP);
        if (lastAttempt == null) {
            return false;
        }

        // Bloquear por 15 minutos después de 10 intentos fallidos
        if (attempts.get() >= 10 &&
            lastAttempt.isAfter(Instant.now().minusSeconds(900))) {
            return true;
        }

        // Limpiar intentos antiguos (más de 1 hora)
        if (lastAttempt.isBefore(Instant.now().minusSeconds(3600))) {
            failedAttempts.remove(clientIP);
            lastFailedAttempt.remove(clientIP);
        }

        return false;
    }

    private void resetFailedAttempts(String clientIP) {
        failedAttempts.remove(clientIP);
        lastFailedAttempt.remove(clientIP);
    }

    private String getClientIP(String details) {
        // Extraer IP de los detalles de autenticación
        if (details != null && details.contains("remoteAddress=")) {
            int start = details.indexOf("remoteAddress=") + 14;
            int end = details.indexOf(",", start);
            if (end == -1) end = details.indexOf("]", start);
            if (end > start) {
                return details.substring(start, end);
            }
        }
        return "unknown";
    }
}
