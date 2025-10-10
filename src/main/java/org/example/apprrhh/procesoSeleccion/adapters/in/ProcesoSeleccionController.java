package org.example.apprrhh.procesoSeleccion.adapters.in;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.apprrhh.procesoSeleccion.application.ProcesoSeleccionService;
import org.example.apprrhh.procesoSeleccion.application.dto.EstadoRequest;

import org.example.apprrhh.procesoSeleccion.application.dto.ProcesoSeleccionDTO;
import org.example.apprrhh.procesoSeleccion.application.dto.ProcesoSeleccionRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/proceso-seleccion")
@RequiredArgsConstructor
@Tag(name = "ProcesoSeleccion", description = "Gestión de procesos de selección")
@SecurityRequirement(name = "bearerAuth")
@PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
public class ProcesoSeleccionController {

    private final ProcesoSeleccionService service;

    @Operation(summary = "Crear proceso", description = "Crea un nuevo proceso de selección")
    @ApiResponses({ @ApiResponse(responseCode = "201", description = "Creado") })
    @PostMapping
    public ResponseEntity<ProcesoSeleccionDTO> crear(
            @RequestBody(description = "Datos del proceso",
                required = true,
                content = @Content(schema = @Schema(implementation = ProcesoSeleccionRequest.class)))
            @Valid @org.springframework.web.bind.annotation.RequestBody ProcesoSeleccionRequest request) {
        return ResponseEntity.ok(service.crear(request));
    }

    @Operation(summary = "Obtener proceso", description = "Obtiene un proceso por ID")
    @ApiResponses({ @ApiResponse(responseCode = "200", description = "OK"), @ApiResponse(responseCode = "404", description = "No encontrado") })
    @GetMapping("/{id}")
    public  ResponseEntity<ProcesoSeleccionDTO> obtener(
            @Parameter(description = "ID del proceso", required = true)
            @PathVariable Long id) {
        return ResponseEntity.ok(service.obtener(id));
    }

    @Operation(summary = "Listar procesos", description = "Lista paginada de procesos")
    @ApiResponses({ @ApiResponse(responseCode = "200", description = "OK") })
    @GetMapping
    public  ResponseEntity<Page<ProcesoSeleccionDTO>> listar(
            @Parameter(description = "Parámetros de paginación") Pageable pageable) {
        return ResponseEntity.ok(service.listar(pageable));
    }

    @Operation(summary = "Eliminar proceso", description = "Elimina un proceso por ID")
    @ApiResponses({ @ApiResponse(responseCode = "204", description = "Eliminado") })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(
            @Parameter(description = "ID del proceso a eliminar", required = true)
            @PathVariable Long id) {
        service.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Actualizar proceso", description = "Actualiza un proceso existente")
    @ApiResponses({ @ApiResponse(responseCode = "200", description = "Actualizado") })
    @PutMapping("/{id}")
    public  ResponseEntity<ProcesoSeleccionDTO> actualizar(
            @Parameter(description = "ID del proceso a actualizar", required = true)
            @PathVariable Long id,
            @RequestBody(description = "Datos del proceso",
                required = true,
                content = @Content(schema = @Schema(implementation = ProcesoSeleccionRequest.class)))
            @org.springframework.web.bind.annotation.RequestBody @Valid ProcesoSeleccionRequest request) {
        return ResponseEntity.ok(service.actualizar(id, request));
    }

    @Operation(summary = "Cambiar estado", description = "Cambia el estado de un proceso")
    @ApiResponses({ @ApiResponse(responseCode = "200", description = "Estado actualizado") })
    @PutMapping("/{id}/estado")
    public  ResponseEntity<ProcesoSeleccionDTO> cambiarEstado(
            @Parameter(description = "ID del proceso", required = true)
            @PathVariable Long id,
            @RequestBody(description = "Nuevo estado del proceso",
                required = true,
                content = @Content(schema = @Schema(implementation = EstadoRequest.class)))
            @org.springframework.web.bind.annotation.RequestBody @Valid EstadoRequest request) {
        return ResponseEntity.ok(service.cambiarEstado(id, request));
    }
}