package org.example.apprrhh.vacante.adapters.in;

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
import org.example.apprrhh.vacante.application.VacanteService;
import org.example.apprrhh.vacante.application.dto.VacanteDTO;
import org.example.apprrhh.vacante.application.dto.VacanteRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/api/vacante")
@RequiredArgsConstructor
@Tag(name = "Vacantes", description = "APIs para gestión de vacantes")
@SecurityRequirement(name = "bearerAuth")
@PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
public class VacanteController {

    private final VacanteService service;

    @Operation(summary = "Crear vacante", description = "Crea una nueva vacante")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Vacante creada"),
        @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
        @ApiResponse(responseCode = "401", description = "No autorizado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @PostMapping
    public  ResponseEntity<VacanteDTO> crear(
            @RequestBody(description = "Datos de la vacante a crear",
                required = true,
                content = @Content(schema = @Schema(implementation = VacanteRequest.class)))
            @org.springframework.web.bind.annotation.RequestBody @Valid VacanteRequest request) {
        return ResponseEntity.ok(service.crear(request));
    }

    @Operation(summary = "Obtener vacante", description = "Obtiene una vacante por su ID")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "OK"),
        @ApiResponse(responseCode = "404", description = "No encontrada"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @GetMapping("/{id}")
    public  ResponseEntity<VacanteDTO> obtener(
            @Parameter(description = "Identificador de la vacante", required = true, example = "1")
            @PathVariable Long id) {
        return ResponseEntity.ok(service.obtener(id));
    }

    @Operation(summary = "Listar vacantes", description = "Lista paginada de vacantes")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "OK"),
            @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
            @ApiResponse(responseCode = "401", description = "No autorizado"),
            @ApiResponse(responseCode = "403", description = "Prohibido"),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @GetMapping
    public ResponseEntity<Page<VacanteDTO>> listar(
            @Parameter(description = "Parámetros de paginación") Pageable pageable) {
        return ResponseEntity.ok(service.listar(pageable));
    }

    @Operation(summary = "Actualizar vacante", description = "Actualiza una vacante existente")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Actualizada"),
        @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
        @ApiResponse(responseCode = "404", description = "No encontrada"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @PutMapping("/{id}")
    public  ResponseEntity<VacanteDTO> actualizar(
            @Parameter(description = "Identificador de la vacante", required = true, example = "1")
            @PathVariable Long id,
            @RequestBody(description = "Datos de la vacante a actualizar",
                required = true,
                content = @Content(schema = @Schema(implementation = VacanteRequest.class)))
            @org.springframework.web.bind.annotation.RequestBody @Valid VacanteRequest request) {
        return ResponseEntity.ok(service.actualizar(id, request));
    }

    @Operation(summary = "Eliminar vacante", description = "Elimina una vacante por su ID")
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Eliminada"),
        @ApiResponse(responseCode = "404", description = "No encontrada"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(
            @Parameter(description = "Identificador de la vacante", required = true, example = "1")
            @PathVariable Long id) {
        service.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Buscar por estado", description = "Busca vacantes por estado")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "OK"),
            @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
            @ApiResponse(responseCode = "401", description = "No autorizado"),
            @ApiResponse(responseCode = "403", description = "Prohibido"),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @GetMapping("/estado/{estado}")
    public  ResponseEntity<Page<VacanteDTO>> buscarPorEstado(
            @Parameter(description = "Estado de la vacante", example = "ABIERTA")
            @PathVariable String estado,
            @Parameter(description = "Parámetros de paginación") Pageable pageable) {
        return ResponseEntity.ok(service.buscarPorEstado(estado, pageable));
    }

    @Operation(summary = "Búsqueda por título", description = "Busca vacantes que contengan el título indicado")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "OK"),
            @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
            @ApiResponse(responseCode = "401", description = "No autorizado"),
            @ApiResponse(responseCode = "403", description = "Prohibido"),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @GetMapping("/buscar")
    public  ResponseEntity<Page<VacanteDTO>> buscarPorTitulo(
            @Parameter(description = "Criterio de búsqueda por título", example = "Desarrollador")
            @RequestParam String titulo,
            @Parameter(description = "Parámetros de paginación") Pageable pageable) {
        return ResponseEntity.ok(service.buscarPorTitulo(titulo, pageable));
    }

    @Operation(summary = "Cerrar vacante", description = "Cierra una vacante abierta")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Cerrada"),
        @ApiResponse(responseCode = "404", description = "No encontrada"),
            @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
            @ApiResponse(responseCode = "401", description = "No autorizado"),
            @ApiResponse(responseCode = "403", description = "Prohibido"),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @PostMapping("/{id}/cerrar")
    public  ResponseEntity<VacanteDTO> cerrarVacante(
            @Parameter(description = "Identificador de la vacante a cerrar", required = true, example = "1")
            @PathVariable Long id) {
        return ResponseEntity.ok(service.cerrarVacante(id));
    }
}