package org.example.apprrhh.plantillaPlanilla.adapters.in;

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
import org.example.apprrhh.plantillaPlanilla.application.PlantillaPlanillaService;
import org.example.apprrhh.plantillaPlanilla.application.dto.PlantillaPlanillaDTO;
import org.example.apprrhh.plantillaPlanilla.application.dto.PlantillaPlanillaRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/plantilla-planilla")
@RequiredArgsConstructor
@Tag(name = "PlantillaPlanilla", description = "Gestión de plantillas de planilla")
@SecurityRequirement(name = "bearerAuth")
@PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
public class PlantillaPlanillaController {

    private final PlantillaPlanillaService service;

    @Operation(summary = "Crear plantilla", description = "Crea una nueva plantilla de planilla")
    @ApiResponses({ @ApiResponse(responseCode = "201", description = "Creada") })
    @PostMapping
    public ResponseEntity<PlantillaPlanillaDTO> create(
            @RequestBody(description = "Datos de la plantilla",
                required = true,
                content = @Content(schema = @Schema(implementation = PlantillaPlanillaRequest.class)))
            @org.springframework.web.bind.annotation.RequestBody @Valid PlantillaPlanillaRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(req));
    }

    @Operation(summary = "Listar plantillas", description = "Lista paginada de plantillas")
    @ApiResponses({ @ApiResponse(responseCode = "200", description = "OK") })
    @GetMapping
    public Page<PlantillaPlanillaDTO> listar(
            @Parameter(description = "Parámetros de paginación") Pageable pageable) {
        return service.findAll(pageable);
    }

    @Operation(summary = "Obtener plantilla", description = "Obtiene una plantilla por ID")
    @ApiResponses({ @ApiResponse(responseCode = "200", description = "OK"), @ApiResponse(responseCode = "404", description = "No encontrada") })
    @GetMapping("/{id}")
    public PlantillaPlanillaDTO get(
            @Parameter(description = "ID de la plantilla", required = true)
            @PathVariable Long id) {
        return service.findById(id);
    }

    @Operation(summary = "Actualizar plantilla", description = "Actualiza una plantilla existente")
    @ApiResponses({ @ApiResponse(responseCode = "200", description = "Actualizada") })
    @PutMapping("/{id}")
    public PlantillaPlanillaDTO update(
            @Parameter(description = "ID de la plantilla a actualizar", required = true)
            @PathVariable Long id,
            @RequestBody(description = "Datos de la plantilla",
                required = true,
                content = @Content(schema = @Schema(implementation = PlantillaPlanillaRequest.class)))
            @org.springframework.web.bind.annotation.RequestBody @Valid PlantillaPlanillaRequest req) {
        return service.update(id, req);
    }

    @Operation(summary = "Eliminar plantilla", description = "Elimina una plantilla por ID")
    @ApiResponses({ @ApiResponse(responseCode = "204", description = "Eliminada") })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @Parameter(description = "ID de la plantilla a eliminar", required = true)
            @PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Clonar plantilla", description = "Clona una plantilla existente")
    @ApiResponses({ @ApiResponse(responseCode = "200", description = "Clonada") })
    @PostMapping("/{id}/clonar")
    public PlantillaPlanillaDTO clonar(
            @Parameter(description = "ID de la plantilla a clonar", required = true)
            @PathVariable Long id) {
        return service.clonar(id);
    }

    @Operation(summary = "Previsualizar plantilla", description = "Devuelve una previsualización de la plantilla")
    @ApiResponses({ @ApiResponse(responseCode = "200", description = "OK") })
    @GetMapping("/{id}/previsualizar")
    public String previsualizar(
            @Parameter(description = "ID de la plantilla", required = true)
            @PathVariable Long id) {
        return service.previsualizar(id);
    }
}