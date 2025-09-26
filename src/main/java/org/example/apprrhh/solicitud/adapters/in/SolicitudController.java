package org.example.apprrhh.solicitud.adapters.in;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.apprrhh.solicitud.application.SolicitudService;
import org.example.apprrhh.solicitud.application.dto.EstadisticaEstadoDTO;
import org.example.apprrhh.solicitud.application.dto.SolicitudDTO;
import org.example.apprrhh.solicitud.application.dto.SolicitudRequest;
import org.example.apprrhh.solicitud.domain.EstadoSolicitud;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Solicitudes", description = "Operaciones relacionadas con la gestión de solicitudes de empleados")
@RestController
@RequestMapping("/api/solicitudes")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
public class SolicitudController {

    private final SolicitudService service;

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
}