package org.example.apprrhh.justificacion.adapters.in;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.apprrhh.justificacion.application.JustificacionService;
import org.example.apprrhh.justificacion.application.dto.JustificacionDTO;
import org.example.apprrhh.justificacion.application.dto.JustificacionDecisionRequest;
import org.example.apprrhh.justificacion.application.dto.JustificacionRequest;
import org.example.apprrhh.justificacion.domain.EstadoJustificacion;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;


@Tag(name = "Justificaciones", description = "Operaciones relacionadas con la gestión de justificaciones de empleados")
@RestController
@RequestMapping("/api/justificaciones")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
public class JustificacionController {

    private final JustificacionService service;

    @Operation(summary = "Crear justificación", description = "Crea una nueva justificación")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "OK"),
        @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @PostMapping
    public ResponseEntity<JustificacionDTO> crear(@Valid @RequestBody JustificacionRequest request) {
        return ResponseEntity.ok(service.crear(request));
    }

    @Operation(summary = "Decidir justificación", description = "Aprueba o rechaza una justificación")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "OK"),
        @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "404", description = "No encontrado"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @PutMapping("/{id}/decidir")
    public ResponseEntity<JustificacionDTO> decidir(
            @PathVariable Long id,
            @Valid @RequestBody JustificacionDecisionRequest request) {
        return ResponseEntity.ok(service.decidir(id, request));
    }

    @Operation(summary = "Actualizar justificación", description = "Actualiza los datos de una justificación")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Actualizado"),
        @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "404", description = "No encontrado"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @PutMapping("/{id}")
    public ResponseEntity<JustificacionDTO> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody JustificacionRequest request) {
        return ResponseEntity.ok(service.actualizar(id, request));
    }

    @Operation(summary = "Eliminar justificación", description = "Elimina una justificación por ID")
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Eliminado"),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "404", description = "No encontrado"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        service.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Listar por empleado", description = "Lista justificaciones por ID de empleado")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "OK"),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @GetMapping("/empleado/{idEmpleado}")
    public ResponseEntity<Page<JustificacionDTO>> listarPorEmpleado(@PathVariable Long idEmpleado, Pageable pageable) {
        return ResponseEntity.ok(service.listarPorEmpleado(idEmpleado, pageable));
    }

    @Operation(summary = "Listar por estado", description = "Lista justificaciones por estado")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "OK"),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @GetMapping("/estado/{estado}")
    public ResponseEntity<Page<JustificacionDTO>> listarPorEstado(@PathVariable String estado, Pageable pageable) {
        return ResponseEntity.ok(service.listarPorEstado(estado, pageable));
    }

    @Operation(summary = "Listar por empleado y estado", description = "Lista justificaciones por empleado y estado")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "OK"),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @GetMapping("/empleado/{idEmpleado}/estado/{estado}")
    public ResponseEntity<Page<JustificacionDTO>> obtenerPorEmpleadoYEstado(
            @PathVariable Long idEmpleado,
            @PathVariable EstadoJustificacion estado,
            Pageable pageable
    ) {
        return ResponseEntity.ok(service.obtenerPorEmpleadoYEstado(idEmpleado, estado, pageable));
    }

    @Operation(summary = "Listar justificaciones", description = "Lista paginada de justificaciones")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "OK"),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @GetMapping
    public ResponseEntity<Page<JustificacionDTO>> listar(Pageable pageable) {
        return ResponseEntity.ok(service.listar(pageable));
    }
}