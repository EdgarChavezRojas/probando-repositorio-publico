package org.example.apprrhh.flujoAprobacion.adapters.in;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import lombok.RequiredArgsConstructor;
import org.example.apprrhh.flujoAprobacion.application.FlujoAprobacionService;
import org.example.apprrhh.flujoAprobacion.application.dto.FlujoAprobacionDTO;
import org.example.apprrhh.flujoAprobacion.application.dto.FlujoAprobacionRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/api/flujo-aprobacion")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "FlujoAprobacion", description = "Gestión de flujo de aprobación")
@PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
public class FlujoAprobacionController {

    private final FlujoAprobacionService service;

    @Operation(summary = "Crear flujo", description = "Crea un nuevo flujo de aprobación")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Creado"),
        @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @PostMapping
    public ResponseEntity<FlujoAprobacionDTO> create(
            @RequestBody(description = "Datos del flujo",
                required = true,
                content = @Content(schema = @Schema(implementation = FlujoAprobacionRequest.class)))
            @org.springframework.web.bind.annotation.RequestBody FlujoAprobacionRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(req));
    }

    @Operation(summary = "Listar flujos", description = "Lista paginada de flujos de aprobación")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "OK"),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @GetMapping
    public ResponseEntity<Page<FlujoAprobacionDTO>> listar(@Parameter(description = "Parámetros de paginación") Pageable pageable) {
        return ResponseEntity.ok(service.listar(pageable));
    }

    @Operation(summary = "Eliminar flujo", description = "Elimina un flujo por ID")
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Eliminado"),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "404", description = "No encontrado"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@Parameter(description = "ID del flujo", required = true) @PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Cambiar estado", description = "Activa o desactiva un flujo de aprobación")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Actualizado"),
        @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "404", description = "No encontrado"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @PatchMapping("/{id}/estado")
    public ResponseEntity<FlujoAprobacionDTO> cambiarEstado(
            @Parameter(description = "ID del flujo", required = true) @PathVariable Long id,
            @Parameter(description = "Estado activo/inactivo", required = true) @RequestParam boolean activo) {
        return ResponseEntity.ok(service.cambiarEstado(id, activo));
    }

    @Operation(summary = "Obtener flujo por ID", description = "Obtiene un flujo de aprobación por su ID")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "OK"),
        @ApiResponse(responseCode = "404", description = "No encontrado"),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @GetMapping("/{id}")
    public ResponseEntity<FlujoAprobacionDTO> obtenerPorId(@Parameter(description = "ID del flujo", required = true) @PathVariable Long id) {
        return ResponseEntity.ok(service.obtenerPorId(id));
    }

    @Operation(summary = "Actualizar flujo", description = "Actualiza los datos de un flujo de aprobación")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Actualizado"),
        @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
        @ApiResponse(responseCode = "404", description = "No encontrado"),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @PutMapping("/{id}")
    public ResponseEntity<FlujoAprobacionDTO> actualizar(
            @Parameter(description = "ID del flujo", required = true) @PathVariable Long id,
            @RequestBody(description = "Datos actualizados del flujo",
                required = true,
                content = @Content(schema = @Schema(implementation = FlujoAprobacionRequest.class)))
            @org.springframework.web.bind.annotation.RequestBody FlujoAprobacionRequest req) {
        return ResponseEntity.ok(service.actualizar(id, req));
    }
}