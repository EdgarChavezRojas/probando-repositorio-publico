package org.example.apprrhh.notificacion.adapters.in;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.Parameter;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.apprrhh.notificacion.application.NotificacionService;
import org.example.apprrhh.notificacion.application.dto.EnviarNotificacionRequest;
import org.example.apprrhh.notificacion.application.dto.RegistrarTokenRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.Map;

@RestController
@RequestMapping("/api/notificaciones")
@RequiredArgsConstructor
@Tag(name = "Notificaciones", description = "Gestión de notificaciones a empleados")
@SecurityRequirement(name = "bearerAuth")
public class NotificacionController {

    private final NotificacionService service;

    @Operation(summary = "Enviar notificación", description = "Envía una notificación push")
    @ApiResponses({ @ApiResponse(responseCode = "202", description = "Aceptada"), @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
            @ApiResponse(responseCode = "401", description = "No autorizado"),
            @ApiResponse(responseCode = "403", description = "Prohibido"),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor")})
    @PostMapping
    public ResponseEntity<?> enviar(@Parameter(description = "Cuerpo de la notificación") @Valid @RequestBody EnviarNotificacionRequest request) {
        return ResponseEntity.status(HttpStatus.ACCEPTED).body(service.enviar(request));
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
    public ResponseEntity<?> registrarToken(@Parameter(description = "Cuerpo del token") @Valid @RequestBody RegistrarTokenRequest request) {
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
}