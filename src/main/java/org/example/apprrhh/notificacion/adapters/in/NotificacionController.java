package org.example.apprrhh.notificacion.adapters.in;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.Parameter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.apprrhh.notificacion.application.NotificacionService;
import org.example.apprrhh.notificacion.application.NotificacionAuditoriaService;
import org.example.apprrhh.notificacion.application.dto.EnviarNotificacionRequest;
import org.example.apprrhh.notificacion.application.dto.RegistrarTokenRequest;
import org.example.apprrhh.notificacion.infrastructure.AlertingService;
import org.example.apprrhh.notificacion.infrastructure.RateLimitingConfig.RateLimitingService;
import org.example.apprrhh.notificacion.infrastructure.RateLimitExceededException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/notificaciones")
@RequiredArgsConstructor
@Tag(name = "Notificaciones", description = "Gestión de notificaciones a empleados")
@SecurityRequirement(name = "bearerAuth")
public class NotificacionController {

    private final NotificacionService service;
    private final RateLimitingService rateLimitingService;
    private final AlertingService alertingService;
    private final NotificacionAuditoriaService auditoriaService;

    @Operation(summary = "Enviar notificación", description = "Envía una notificación push")
    @ApiResponses({ @ApiResponse(responseCode = "202", description = "Aceptada"), @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
            @ApiResponse(responseCode = "401", description = "No autorizado"),
            @ApiResponse(responseCode = "403", description = "Prohibido"),
            @ApiResponse(responseCode = "429", description = "Rate limit excedido"),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor")})
    @PostMapping
    public ResponseEntity<?> enviar(@Parameter(description = "Cuerpo de la notificación") @Valid @RequestBody EnviarNotificacionRequest request,
                                   HttpServletRequest httpRequest) {
        String clientIP = getClientIP(httpRequest);

        // Verificar rate limiting por usuario
        if (!rateLimitingService.isAllowedForUser(request.idEmpleado())) {
            int remaining = rateLimitingService.getRemainingForUser(request.idEmpleado());

            // Enviar alerta de rate limit excedido
            alertingService.enviarAlertaRateLimitExcedido("usuario",
                    request.idEmpleado().toString(), clientIP);

            throw new RateLimitExceededException("usuario " + request.idEmpleado(), remaining);
        }

        // Verificar rate limiting por IP - CORREGIDO: lógica estaba invertida
        if (rateLimitingService.isAllowedForIp(clientIP)) {
            int remaining = rateLimitingService.getRemainingForIp(clientIP);

            // Enviar alerta de rate limit excedido
            alertingService.enviarAlertaRateLimitExcedido("IP", clientIP, clientIP);

            throw new RateLimitExceededException("IP " + clientIP, remaining);
        }

        var result = service.enviar(request, clientIP,
                                   httpRequest.getHeader("User-Agent"),
                                   getCurrentUserEmail());

        // Agregar headers de rate limiting
        HttpHeaders headers = new HttpHeaders();
        headers.add("X-RateLimit-Remaining-User", String.valueOf(rateLimitingService.getRemainingForUser(request.idEmpleado())));
        headers.add("X-RateLimit-Remaining-IP", String.valueOf(rateLimitingService.getRemainingForIp(clientIP)));

        return ResponseEntity.status(HttpStatus.ACCEPTED).headers(headers).body(result);
    }

    @Operation(summary = "Marcar como leída", description = "Marca una notificación como leída")
    @ApiResponses({ @ApiResponse(responseCode = "204", description = "Actualizada"), @ApiResponse(responseCode = "404", description = "No encontrada"),
            @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
            @ApiResponse(responseCode = "401", description = "No autorizado"),
            @ApiResponse(responseCode = "403", description = "Prohibido"),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor")})
    @PatchMapping("/{id}/leida")
    public ResponseEntity<?> marcarLeida(@Parameter(description = "ID de la notificación", required = true) @PathVariable Long id) {
        service.marcarLeida(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Listar por empleado", description = "Lista notificaciones por empleado")
    @ApiResponses({ @ApiResponse(responseCode = "200", description = "OK"),
            @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
            @ApiResponse(responseCode = "401", description = "No autorizado"),
            @ApiResponse(responseCode = "403", description = "Prohibido"),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor")})
    @GetMapping("/empleado/{idEmpleado}")
    public ResponseEntity<?> listarPorEmpleado(@Parameter(description = "ID del empleado", required = true) @PathVariable Long idEmpleado, @Parameter(description = "Parámetros de paginación") Pageable pageable) {
        return ResponseEntity.ok(service.listarPorEmpleado(idEmpleado, pageable));
    }

    @Operation(summary = "Listar por rango", description = "Lista notificaciones por rango de fecha y hora")
    @ApiResponses({ @ApiResponse(responseCode = "200", description = "OK"),
            @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
            @ApiResponse(responseCode = "401", description = "No autorizado"),
            @ApiResponse(responseCode = "403", description = "Prohibido"),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor")})
    @GetMapping("/rango")
    public ResponseEntity<?> listarPorRango(
            @Parameter(description = "Desde (ISO-8601)") @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime desde,
            @Parameter(description = "Hasta (ISO-8601)") @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime hasta,
            @Parameter(description = "Parámetros de paginación") Pageable pageable) {
        return ResponseEntity.ok(service.listarPorRango(desde, hasta, pageable));
    }

    @Operation(summary = "Analytics por estado", description = "Devuelve métricas por estado de notificaciones del empleado")
    @ApiResponses({ @ApiResponse(responseCode = "200", description = "OK"),
            @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
            @ApiResponse(responseCode = "401", description = "No autorizado"),
            @ApiResponse(responseCode = "403", description = "Prohibido"),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor")})
    @GetMapping("/analytics/estado/{idEmpleado}")
    public ResponseEntity<Map<?,?>> analytics(@Parameter(description = "ID del empleado", required = true) @PathVariable Long idEmpleado) {
        return ResponseEntity.ok(service.analyticsPorEstado(idEmpleado));
    }

    @Operation(summary = "Registrar token", description = "Registra token de dispositivo para notificaciones")
    @ApiResponses({ @ApiResponse(responseCode = "201", description = "Creado"),
            @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
            @ApiResponse(responseCode = "401", description = "No autorizado"),
            @ApiResponse(responseCode = "403", description = "Prohibido"),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor")})
    @PostMapping("/tokens")
    public ResponseEntity<?> registrarToken(@Parameter(description = "Cuerpo del token") @Valid @RequestBody RegistrarTokenRequest request,
                                           HttpServletRequest httpRequest) {
        // Rate limiting para registro de tokens
        String clientIP = getClientIP(httpRequest);
        if (rateLimitingService.isAllowedForIp(clientIP)) {
            int remaining = rateLimitingService.getRemainingForIp(clientIP);

            // Enviar alerta de rate limit excedido
            alertingService.enviarAlertaRateLimitExcedido("IP", clientIP, clientIP);

            throw new RateLimitExceededException("IP " + clientIP, remaining);
        }

        service.registrarToken(request);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @Operation(summary = "Desactivar token", description = "Desactiva un token de dispositivo")
    @ApiResponses({ @ApiResponse(responseCode = "204", description = "Eliminado"),
            @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
            @ApiResponse(responseCode = "401", description = "No autorizado"),
            @ApiResponse(responseCode = "403", description = "Prohibido"),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor")})
    @DeleteMapping("/tokens/{token}")
    public ResponseEntity<?> desactivarToken(@Parameter(description = "Token a desactivar", required = true) @PathVariable String token) {
        service.desactivarToken(token);
        return ResponseEntity.noContent().build();
    }


    @Operation(summary = "Obtener historial de auditoría", description = "Obtiene el historial completo de auditoría de una notificación específica")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "OK"),
        @ApiResponse(responseCode = "401", description = "No autorizado"),
        @ApiResponse(responseCode = "403", description = "Acceso denegado - Solo administradores"),
        @ApiResponse(responseCode = "404", description = "Notificación no encontrada"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @GetMapping("/auditoria/notificacion/{idNotificacion}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Page<org.example.apprrhh.notificacion.domain.NotificacionAuditoria>> obtenerHistorialNotificacion(
            @Parameter(description = "ID de la notificación", required = true) @PathVariable Long idNotificacion,
            @Parameter(description = "Parámetros de paginación") Pageable pageable) {

        var historial = auditoriaService.obtenerHistorialNotificacion(idNotificacion, pageable);
        return ResponseEntity.ok(historial);
    }

    @Operation(summary = "Obtener auditoría por usuario", description = "Obtiene todas las acciones de auditoría realizadas por un usuario específico")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "OK"),
        @ApiResponse(responseCode = "401", description = "No autorizado"),
        @ApiResponse(responseCode = "403", description = "Acceso denegado - Solo administradores"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @GetMapping("/auditoria/usuario/{usuarioId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Page<org.example.apprrhh.notificacion.domain.NotificacionAuditoria>> obtenerAuditoriaPorUsuario(
            @Parameter(description = "ID del usuario", required = true) @PathVariable Long usuarioId,
            @Parameter(description = "Parámetros de paginación") Pageable pageable) {

        var auditoria = auditoriaService.obtenerAuditoriaPorUsuario(usuarioId, pageable);
        return ResponseEntity.ok(auditoria);
    }

    @Operation(summary = "Obtener auditoría por acción", description = "Obtiene auditoría filtrada por tipo de acción específico")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "OK"),
        @ApiResponse(responseCode = "401", description = "No autorizado"),
        @ApiResponse(responseCode = "403", description = "Acceso denegado - Solo administradores"),
        @ApiResponse(responseCode = "400", description = "Acción inválida"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @GetMapping("/auditoria/accion/{accion}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Page<org.example.apprrhh.notificacion.domain.NotificacionAuditoria>> obtenerAuditoriaPorAccion(
            @Parameter(description = "Tipo de acción (CREACION, ENVIO_EXITOSO, ENVIO_FALLIDO, MARCADO_LEIDO, TOKEN_REGISTRADO, TOKEN_DESACTIVADO)", required = true)
            @PathVariable org.example.apprrhh.notificacion.domain.AccionAuditoria accion,
            @Parameter(description = "Parámetros de paginación") Pageable pageable) {

        var auditoria = auditoriaService.obtenerAuditoriaPorAccion(accion, pageable);
        return ResponseEntity.ok(auditoria);
    }

    @Operation(summary = "Obtener auditoría por rango de fechas", description = "Obtiene auditoría en un período específico de tiempo")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "OK"),
        @ApiResponse(responseCode = "401", description = "No autorizado"),
        @ApiResponse(responseCode = "403", description = "Acceso denegado - Solo administradores"),
        @ApiResponse(responseCode = "400", description = "Rango de fechas inválido"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @GetMapping("/auditoria/rango")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<org.example.apprrhh.notificacion.domain.NotificacionAuditoria>> obtenerAuditoriaPorRangoFechas(
            @Parameter(description = "Fecha y hora de inicio (ISO-8601)", required = true)
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime inicio,
            @Parameter(description = "Fecha y hora de fin (ISO-8601)", required = true)
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fin) {

        if (fin.isBefore(inicio)) {
            throw new IllegalArgumentException("La fecha de fin no puede ser anterior a la fecha de inicio");
        }

        var auditoria = auditoriaService.obtenerAuditoriaPorRangoFechas(inicio, fin);
        return ResponseEntity.ok(auditoria);
    }

    @Operation(summary = "Contar acciones desde fecha", description = "Cuenta las ocurrencias de un tipo de acción desde una fecha específica")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "OK"),
        @ApiResponse(responseCode = "401", description = "No autorizado"),
        @ApiResponse(responseCode = "403", description = "Acceso denegado - Solo administradores"),
        @ApiResponse(responseCode = "400", description = "Parámetros inválidos"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @GetMapping("/auditoria/conteo/{accion}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> contarAccionesDesdeFecha(
            @Parameter(description = "Tipo de acción a contar", required = true)
            @PathVariable org.example.apprrhh.notificacion.domain.AccionAuditoria accion,
            @Parameter(description = "Fecha desde la cual contar (ISO-8601)", required = true)
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime desde) {

        long contador = auditoriaService.contarAccionesDesdeFecha(accion, desde);

        Map<String, Object> resultado = new HashMap<>();
        resultado.put("accion", accion);
        resultado.put("fechaDesde", desde);
        resultado.put("contador", contador);
        resultado.put("fechaConsulta", LocalDateTime.now());

        return ResponseEntity.ok(resultado);
    }

    @Operation(summary = "Obtener estadísticas de auditoría", description = "Genera un reporte completo de estadísticas de auditoría desde una fecha")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "OK"),
        @ApiResponse(responseCode = "401", description = "No autorizado"),
        @ApiResponse(responseCode = "403", description = "Acceso denegado - Solo administradores"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @GetMapping("/auditoria/estadisticas")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<org.example.apprrhh.notificacion.application.dto.AuditoriaStats> obtenerEstadisticasAuditoria(
            @Parameter(description = "Fecha de inicio para las estadísticas (ISO-8601)", required = true)
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fechaInicio) {

        var estadisticas = auditoriaService.obtenerEstadisticasAuditoria(fechaInicio);
        return ResponseEntity.ok(estadisticas);
    }

    @Operation(summary = "Detectar actividad sospechosa", description = "Analiza patrones anómalos y detecta posible actividad sospechosa en el sistema")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "OK"),
        @ApiResponse(responseCode = "401", description = "No autorizado"),
        @ApiResponse(responseCode = "403", description = "Acceso denegado - Solo administradores"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @GetMapping("/auditoria/seguridad/alertas")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<org.example.apprrhh.notificacion.application.dto.AlertaSeguridad>> detectarActividadSospechosa(
            @Parameter(description = "Fecha desde la cual analizar (ISO-8601). Por defecto: últimas 24 horas")
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fechaInicio) {

        if (fechaInicio == null) {
            fechaInicio = LocalDateTime.now().minusHours(24);
        }

        var alertas = auditoriaService.detectarActividadSospechosa(fechaInicio);
        return ResponseEntity.ok(alertas);
    }

    @Operation(summary = "Resumen de actividad", description = "Obtiene un resumen de la actividad reciente para el dashboard de administración")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "OK"),
        @ApiResponse(responseCode = "401", description = "No autorizado"),
        @ApiResponse(responseCode = "403", description = "Acceso denegado - Solo administradores"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @GetMapping("/auditoria/dashboard/resumen")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<org.example.apprrhh.notificacion.application.dto.ResumenActividad> obtenerResumenActividad() {
        var resumen = auditoriaService.obtenerResumenActividad();
        return ResponseEntity.ok(resumen);
    }



    private String getClientIP(HttpServletRequest request) {
        String xfHeader = request.getHeader("X-Forwarded-For");
        if (xfHeader != null && !xfHeader.isEmpty()) {
            return xfHeader.split(",")[0].trim();
        }
        String xrHeader = request.getHeader("X-Real-IP");
        if (xrHeader != null && !xrHeader.isEmpty()) {
            return xrHeader;
        }
        return request.getRemoteAddr();
    }

    private String getCurrentUserEmail() {

        Authentication auth =
            org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated()) {
            return auth.getName();
        }
        return null;
    }
}
