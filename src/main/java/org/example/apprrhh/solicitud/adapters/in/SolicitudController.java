package org.example.apprrhh.solicitud.adapters.in;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Parameter;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.apprrhh.solicitud.application.SolicitudService;
import org.example.apprrhh.solicitud.application.SolicitudAuditoriaService;
import org.example.apprrhh.solicitud.application.dto.EstadisticaEstadoDTO;
import org.example.apprrhh.solicitud.application.dto.SolicitudDTO;
import org.example.apprrhh.solicitud.application.dto.SolicitudRequest;
import org.example.apprrhh.solicitud.application.dto.SolicitudAuditoriaResponse;
import org.example.apprrhh.solicitud.domain.EstadoSolicitud;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@Tag(name = "Solicitudes", description = "Operaciones relacionadas con la gestión de solicitudes de empleados")
@RestController
@RequestMapping("/api/solicitudes")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
public class SolicitudController {

    private final SolicitudService service;
    private final SolicitudAuditoriaService auditoriaService;

    @Operation(summary = "Crear solicitud", description = "Crea una nueva solicitud.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Solicitud creada", content = @Content(schema = @Schema(implementation = SolicitudDTO.class))),
        @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @PostMapping
    public ResponseEntity<SolicitudDTO> crear(@RequestBody @Valid SolicitudRequest request) {
        return ResponseEntity.ok(service.crear(request ));
    }

    @Operation(summary = "Actualizar solicitud", description = "Actualiza una solicitud existente.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Solicitud actualizada", content = @Content(schema = @Schema(implementation = SolicitudDTO.class))),
        @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "404", description = "No encontrada"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @PutMapping("/{id}")
    public ResponseEntity<SolicitudDTO> actualizar(@PathVariable Long id,
                                                   @RequestBody @Valid SolicitudRequest request
                                                  ) {
        return ResponseEntity.ok(service.actualizar(id, request));
    }

    @Operation(summary = "Eliminar solicitud", description = "Elimina una solicitud por su ID.")
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Eliminado correctamente"),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "404", description = "No encontrada"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        service.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Listar solicitudes por empleado", description = "Lista solicitudes por ID de empleado.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Listado paginado", content = @Content(schema = @Schema(implementation = SolicitudDTO.class))),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @GetMapping("/empleado/{idEmpleado}")
    public ResponseEntity<Page<SolicitudDTO>> listarPorEmpleado(@PathVariable Long idEmpleado,
                                                                Pageable pageable) {
        return ResponseEntity.ok(service.listarPorEmpleado(idEmpleado, pageable));
    }

    @Operation(summary = "Listar solicitudes por estado", description = "Lista solicitudes por estado.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Listado paginado", content = @Content(schema = @Schema(implementation = SolicitudDTO.class))),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @GetMapping("/estado/{estado}")
    public ResponseEntity<Page<SolicitudDTO>> listarPorEstado(@PathVariable EstadoSolicitud estado,
                                                              Pageable pageable) {
        return ResponseEntity.ok(service.listarPorEstado(estado, pageable));
    }

    @Operation(summary = "Resumen de solicitudes por tipo", description = "Obtiene un resumen de solicitudes agrupadas por tipo.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Resumen obtenido"),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @GetMapping("/resumen")
    public ResponseEntity<List<Object[]>> resumenPorTipo() {
        return ResponseEntity.ok(service.obtenerResumenPorTipo());
    }

    @Operation(summary = "Estadísticas por estado", description = "Obtiene estadísticas de solicitudes agrupadas por estado.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Estadísticas obtenidas", content = @Content(schema = @Schema(implementation = EstadisticaEstadoDTO.class))),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @GetMapping("/estadisticas/estado")
    public ResponseEntity<List<EstadisticaEstadoDTO>> estadisticasPorEstado() {
        return ResponseEntity.ok(service.obtenerEstadisticasPorEstado());
    }

    @Operation(summary = "Actualizar estado de solicitud", description = "Actualiza el estado de una solicitud.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Estado actualizado", content = @Content(schema = @Schema(implementation = SolicitudDTO.class))),
        @ApiResponse(responseCode = "400", description = "Estado inválido"),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "404", description = "No encontrada"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @PutMapping("/{id}/estado")
    public ResponseEntity<SolicitudDTO> actualizarEstado(
            @PathVariable Long id,
            @RequestParam String nuevoEstado
    ) {
        return ResponseEntity.ok(service.actualizarEstado(id, nuevoEstado));
    }

    // ==== AUDITORÍA - Solo para Administradores ====

    @Operation(summary = "Historial de auditoría de solicitud",
               description = "Obtiene el historial completo de cambios de una solicitud específica")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Historial obtenido exitosamente"),
        @ApiResponse(responseCode = "401", description = "No autorizado"),
        @ApiResponse(responseCode = "403", description = "Acceso denegado - Solo administradores"),
        @ApiResponse(responseCode = "404", description = "Solicitud no encontrada")
    })
    @GetMapping("/{id}/auditoria")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<SolicitudAuditoriaResponse>> obtenerHistorialAuditoria(
            @Parameter(description = "ID de la solicitud", required = true)
            @PathVariable Long id) {
        List<SolicitudAuditoriaResponse> historial = auditoriaService.obtenerAuditoriaPorSolicitud(id);
        return ResponseEntity.ok(historial);
    }

    @Operation(summary = "Historial de auditoría paginado",
               description = "Obtiene el historial de cambios de una solicitud con paginación")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Historial paginado obtenido exitosamente"),
        @ApiResponse(responseCode = "401", description = "No autorizado"),
        @ApiResponse(responseCode = "403", description = "Acceso denegado - Solo administradores")
    })
    @GetMapping("/{id}/auditoria/paginado")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Page<SolicitudAuditoriaResponse>> obtenerHistorialAuditoriaPaginado(
            @Parameter(description = "ID de la solicitud", required = true)
            @PathVariable Long id,
            @Parameter(description = "Parámetros de paginación")
            Pageable pageable) {
        Page<SolicitudAuditoriaResponse> historial = auditoriaService.obtenerAuditoriaPorSolicitudConPaginacion(id, pageable);
        return ResponseEntity.ok(historial);
    }

    @Operation(summary = "Auditoría por rango de fechas",
               description = "Obtiene auditoría de solicitudes en un rango de fechas específico")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Auditoría obtenida exitosamente"),
        @ApiResponse(responseCode = "400", description = "Parámetros de fecha inválidos"),
        @ApiResponse(responseCode = "401", description = "No autorizado"),
        @ApiResponse(responseCode = "403", description = "Acceso denegado - Solo administradores")
    })
    @GetMapping("/auditoria")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<SolicitudAuditoriaResponse>> obtenerAuditoriaPorFechas(
            @Parameter(description = "Fecha de inicio (yyyy-MM-dd'T'HH:mm:ss)", required = true)
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime desde,
            @Parameter(description = "Fecha de fin (yyyy-MM-dd'T'HH:mm:ss)", required = true)
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime hasta) {
        List<SolicitudAuditoriaResponse> auditoria = auditoriaService.obtenerAuditoriaPorFechas(desde, hasta);
        return ResponseEntity.ok(auditoria);
    }

    @Operation(summary = "Auditoría por solicitud y fechas",
               description = "Obtiene auditoría de una solicitud específica en un rango de fechas")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Auditoría obtenida exitosamente"),
        @ApiResponse(responseCode = "400", description = "Parámetros inválidos"),
        @ApiResponse(responseCode = "401", description = "No autorizado"),
        @ApiResponse(responseCode = "403", description = "Acceso denegado - Solo administradores")
    })
    @GetMapping("/{id}/auditoria/fechas")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<SolicitudAuditoriaResponse>> obtenerAuditoriaPorSolicitudYFechas(
            @Parameter(description = "ID de la solicitud", required = true)
            @PathVariable Long id,
            @Parameter(description = "Fecha de inicio", required = true)
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime desde,
            @Parameter(description = "Fecha de fin", required = true)
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime hasta) {
        List<SolicitudAuditoriaResponse> auditoria = auditoriaService.obtenerAuditoriaPorSolicitudYFechas(id, desde, hasta);
        return ResponseEntity.ok(auditoria);
    }

    @Operation(summary = "Auditoría por acción",
               description = "Obtiene auditoría de solicitudes filtrada por tipo de acción")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Auditoría obtenida exitosamente"),
        @ApiResponse(responseCode = "400", description = "Acción inválida"),
        @ApiResponse(responseCode = "401", description = "No autorizado"),
        @ApiResponse(responseCode = "403", description = "Acceso denegado - Solo administradores")
    })
    @GetMapping("/auditoria/accion")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<SolicitudAuditoriaResponse>> obtenerAuditoriaPorAccion(
            @Parameter(description = "Tipo de acción (CREATE, UPDATE, DELETE)", required = true)
            @RequestParam String accion) {
        List<SolicitudAuditoriaResponse> auditoria = auditoriaService.obtenerAuditoriaPorAccion(accion);
        return ResponseEntity.ok(auditoria);
    }

    @Operation(summary = "Auditoría por usuario",
               description = "Obtiene auditoría de solicitudes filtrada por usuario que realizó los cambios")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Auditoría obtenida exitosamente"),
        @ApiResponse(responseCode = "401", description = "No autorizado"),
        @ApiResponse(responseCode = "403", description = "Acceso denegado - Solo administradores")
    })
    @GetMapping("/auditoria/usuario")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<SolicitudAuditoriaResponse>> obtenerAuditoriaPorUsuario(
            @Parameter(description = "Nombre de usuario", required = true)
            @RequestParam String usuario) {
        List<SolicitudAuditoriaResponse> auditoria = auditoriaService.obtenerAuditoriaPorUsuario(usuario);
        return ResponseEntity.ok(auditoria);
    }
}