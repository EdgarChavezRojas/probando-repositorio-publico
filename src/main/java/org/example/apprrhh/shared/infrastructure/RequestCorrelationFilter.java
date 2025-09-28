package org.example.apprrhh.shared.infrastructure;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.NonNull;
import org.slf4j.MDC;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.UUID;

/**
 * Filtro de correlación de requests.
 * Objetivo: Asegura que cada request HTTP que entra al backend tenga un identificador único
 * (requestId) para poder trazarlo en logs, métricas y auditoría. Si el cliente ya envía
 * un header "X-Request-Id" se reutiliza; si no, se genera un UUID nuevo.
 * Uso del MDC (Mapped Diagnostic Context): Inserta el requestId en el contexto de logging
 * para que todos los logs producidos durante el procesamiento de la petición incluyan ese ID.
 * Al finalizar la cadena de filtros se elimina para evitar fugas entre hilos/peticiones.
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE) // Se ejecuta antes que otros filtros para que el requestId esté disponible lo antes posible
public class RequestCorrelationFilter extends OncePerRequestFilter {
    // Nombre del header HTTP usado para transportar el identificador de la petición
    public static final String HEADER_REQUEST_ID = "X-Request-Id";
    // Clave usada dentro del MDC para asociar el requestId con los logs
    public static final String MDC_REQUEST_ID = "requestId";

    @Override
    protected void doFilterInternal(HttpServletRequest request, @NonNull HttpServletResponse response, @NonNull FilterChain filterChain)
            throws ServletException, IOException {
        // 1. Intentar obtener el requestId enviado por el cliente (si existe)
        String requestId = request.getHeader(HEADER_REQUEST_ID);
        // 2. Si no existe o viene vacío, generar uno nuevo (UUID aleatorio)
        if (requestId == null || requestId.isBlank()) {
            requestId = UUID.randomUUID().toString();
        }
        // 3. Poner el requestId en el MDC para que aparezca automáticamente en los logs
        MDC.put(MDC_REQUEST_ID, requestId);
        // 4. Devolver el ID (sea nuevo o reutilizado) al cliente en la respuesta
        response.setHeader(HEADER_REQUEST_ID, requestId);
        try {
            // 5. Continuar con el resto de la cadena de filtros / procesamiento
            filterChain.doFilter(request, response);
        } finally {
            // 6. Limpiar el MDC para evitar contaminar otros requests procesados por el mismo hilo
            MDC.remove(MDC_REQUEST_ID);
        }
    }
}
