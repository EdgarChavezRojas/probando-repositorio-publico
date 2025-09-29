package org.example.apprrhh.notificacion.infrastructure;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.util.HtmlUtils;

import jakarta.servlet.http.HttpServletRequest;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Pattern;

@RestControllerAdvice(basePackages = "org.example.apprrhh.notificacion")
@RequiredArgsConstructor
@Slf4j
public class NotificationExceptionHandler {

    private final AlertingService alertingService;

    private static final Pattern XSS_PATTERN = Pattern.compile(
        "(?i)(<script[^>]*>.*?</script>)|(<.*?javascript:.*?>)|(<.*?onload.*?>)|(<.*?onerror.*?>)|(<.*?onclick.*?>)"
    );

    @ExceptionHandler(RateLimitExceededException.class)
    public ResponseEntity<Map<String, Object>> handleRateLimitExceeded(
            RateLimitExceededException ex, HttpServletRequest request) {

        logSecurityEvent("Rate limit excedido", request, null);

        return buildResponse(HttpStatus.TOO_MANY_REQUESTS, "Rate Limit Exceeded",
                "Límite de solicitudes excedido. Intente nuevamente más tarde.", request)
                .header("Retry-After", "3600")
                .header("X-RateLimit-Remaining", String.valueOf(Math.max(0, ex.getRemainingRequests())))
                .body(createResponseBody(
                        request,
                     Map.of("limitType", sanitize(ex.getLimitType()),
                           "remainingRequests", Math.max(0, ex.getRemainingRequests()))));
    }

    @ExceptionHandler(NotificacionException.class)
    public ResponseEntity<Map<String, Object>> handleNotificacionException(
            NotificacionException ex, HttpServletRequest request) {

        logSecurityEvent("Error de notificación", request, ex.getMessage());
        alertingService.enviarAlertaFalloNotificacion(null, "VALIDATION", sanitize(ex.getMessage()), null);

        return buildResponse(HttpStatus.BAD_REQUEST, "Notification Error",
                "Error en la solicitud de notificación. Verifique los datos enviados.", request).build();
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleGenericException(
            Exception ex, HttpServletRequest request) {

        String traceId = generateTraceId();
        logSecurityEvent("Error inesperado - TraceID: " + traceId, request, ex.getMessage());
        alertingService.enviarAlertaFalloNotificacion(null, "SYSTEM", "Error interno - TraceID: " + traceId, null);

        return buildResponse(HttpStatus.INTERNAL_SERVER_ERROR, "Internal Server Error",
                "Error interno del sistema. Contacte al administrador si persiste el problema.", request,
                Map.of("traceId", traceId)).build();
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, Object>> handleIllegalArgument(
            IllegalArgumentException ex, HttpServletRequest request) {

        logSecurityEvent("Argumento inválido", request, ex.getMessage());
        return buildResponse(HttpStatus.BAD_REQUEST, "Bad Request",
                "Parámetros de solicitud inválidos.", request).build();
    }

    @ExceptionHandler(org.springframework.web.bind.MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleValidationException(
            org.springframework.web.bind.MethodArgumentNotValidException ex, HttpServletRequest request) {

        logSecurityEvent("Error de validación", request, null);

        Map<String, String> fieldErrors = new HashMap<>();
        ex.getBindingResult().getFieldErrors().forEach(error ->
            fieldErrors.put(sanitize(error.getField()), sanitize(error.getDefaultMessage())));

        return buildResponse(HttpStatus.BAD_REQUEST, "Validation Failed",
                "Error de validación en los datos enviados.", request,
                Map.of("fieldErrors", fieldErrors)).build();
    }

    @ExceptionHandler(org.springframework.security.access.AccessDeniedException.class)
    public ResponseEntity<Map<String, Object>> handleAccessDenied(
            org.springframework.security.access.AccessDeniedException ex, HttpServletRequest request) {

        logSecurityEvent("Acceso denegado", request, null);
        return buildResponse(HttpStatus.FORBIDDEN, "Access Denied",
                "No tiene permisos para acceder a este recurso.", request).build();
    }

    // ============= MÉTODOS AUXILIARES =============

    private ResponseEntity.BodyBuilder buildResponse(HttpStatus status, String error, String message,
                                                   HttpServletRequest request) {
        return buildResponse(status, error, message, request, Map.of());
    }

    private ResponseEntity.BodyBuilder buildResponse(HttpStatus status, String error, String message,
                                                   HttpServletRequest request, Map<String, Object> extraData) {
        return ResponseEntity.status(status).headers(getSecurityHeaders());
    }

    private Map<String, Object> createResponseBody(HttpServletRequest request, Map<String, Object> extraData) {
        Map<String, Object> body = new HashMap<>();
        body.put("timestamp", LocalDateTime.now().toString());
        body.put("status", HttpStatus.TOO_MANY_REQUESTS.value());
        body.put("error", "Rate Limit Exceeded");
        body.put("message", sanitize("Límite de solicitudes excedido. Intente nuevamente más tarde."));
        body.put("path", sanitizePath(request.getRequestURI()));
        body.putAll(extraData);
        return body;
    }

    private void logSecurityEvent(String event, HttpServletRequest request, String details) {
        String clientIP = getClientIP(request);
        String path = sanitizePath(request.getRequestURI());
        if (details != null) {
            log.warn("{} desde IP: {} - Path: {} - Detalles: {}", event, clientIP, path, sanitize(details));
        } else {
            log.warn("{} desde IP: {} - Path: {}", event, clientIP, path);
        }
    }

    private String sanitize(String input) {
        if (input == null || input.trim().isEmpty()) return "";

        String sanitized = HtmlUtils.htmlEscape(input).replaceAll("[\\x00-\\x1F\\x7F\\r\\n]", " ");

        if (XSS_PATTERN.matcher(sanitized.toLowerCase()).find()) return "";

        return sanitized.length() > 200 ? sanitized.substring(0, 200) + "..." : sanitized;
    }

    private String sanitizePath(String path) {
        return path == null ? "/unknown" : sanitize(path).replaceAll("[<>\"'&]", "");
    }

    private String getClientIP(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip != null && !ip.trim().isEmpty()) return sanitize(ip.split(",")[0].trim());

        ip = request.getHeader("X-Real-IP");
        if (ip != null && !ip.trim().isEmpty()) return sanitize(ip.trim());

        return request.getRemoteAddr() != null ? sanitize(request.getRemoteAddr()) : "unknown";
    }

    private HttpHeaders getSecurityHeaders() {
        HttpHeaders headers = new HttpHeaders();
        headers.add("X-Content-Type-Options", "nosniff");
        headers.add("X-Frame-Options", "DENY");
        headers.add("X-XSS-Protection", "1; mode=block");
        headers.add("Content-Security-Policy", "default-src 'none'");
        headers.add("Referrer-Policy", "no-referrer");
        return headers;
    }

    private String generateTraceId() {
        return "NOTIF-" + System.currentTimeMillis() + "-" + Integer.toHexString((int) (Math.random() * 65536));
    }
}
