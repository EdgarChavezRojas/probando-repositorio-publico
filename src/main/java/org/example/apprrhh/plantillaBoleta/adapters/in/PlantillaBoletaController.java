package org.example.apprrhh.plantillaBoleta.adapters.in;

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
import org.example.apprrhh.plantillaBoleta.application.PlantillaBoletaService;
import org.example.apprrhh.plantillaBoleta.application.dto.EstructuraBoleta;
import org.example.apprrhh.plantillaBoleta.application.dto.PlantillaBoletaDTO;
import org.example.apprrhh.plantillaBoleta.application.dto.PlantillaBoletaRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/api/plantilla-boleta")
@RequiredArgsConstructor
@Tag(name = "PlantillaBoleta", description = "Gestión de plantillas de boleta")
@SecurityRequirement(name = "bearerAuth")
@PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
public class PlantillaBoletaController {

    private final PlantillaBoletaService service;

    @Operation(summary = "Crear plantilla de boleta", description = "Crea una nueva plantilla de boleta")
    @ApiResponses({ @ApiResponse(responseCode = "201", description = "Creada") })
    @PostMapping
    public ResponseEntity<PlantillaBoletaDTO> create(
            @RequestBody(description = "Datos de la plantilla de boleta",
                required = true,
                content = @Content(schema = @Schema(implementation = PlantillaBoletaRequest.class)))
            @org.springframework.web.bind.annotation.RequestBody PlantillaBoletaRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(request));
    }

    @Operation(summary = "Listar plantillas de boleta", description = "Lista paginada de plantillas de boleta")
    @ApiResponses({ @ApiResponse(responseCode = "200", description = "OK") })
    @GetMapping
    public ResponseEntity<Page<PlantillaBoletaDTO>> findAll(
            @Parameter(description = "Parámetros de paginación") Pageable pageable) {
        return ResponseEntity.ok(service.findAll(pageable));
    }

    @Operation(summary = "Obtener plantilla de boleta", description = "Obtiene una plantilla de boleta por ID")
    @ApiResponses({ @ApiResponse(responseCode = "200", description = "OK"), @ApiResponse(responseCode = "404", description = "No encontrada") })
    @GetMapping("/{id}")
    public ResponseEntity<PlantillaBoletaDTO> findById(
            @Parameter(description = "ID de la plantilla", required = true)
            @PathVariable Long id) {
        return ResponseEntity.ok(service.findById(id));
    }

    @Operation(summary = "Eliminar plantilla de boleta", description = "Elimina una plantilla por ID")
    @ApiResponses({ @ApiResponse(responseCode = "204", description = "Eliminada") })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @Parameter(description = "ID de la plantilla a eliminar", required = true)
            @PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Actualizar plantilla de boleta", description = "Actualiza una plantilla existente")
    @ApiResponses({ @ApiResponse(responseCode = "200", description = "Actualizada") })
    @PutMapping("/{id}")
    public PlantillaBoletaDTO update(
            @Parameter(description = "ID de la plantilla a actualizar", required = true)
            @PathVariable Long id,
            @RequestBody(description = "Datos de la plantilla de boleta",
                required = true,
                content = @Content(schema = @Schema(implementation = PlantillaBoletaRequest.class)))
            @org.springframework.web.bind.annotation.RequestBody PlantillaBoletaRequest request
    ) {
        return service.update(id, request);
    }

    @Operation(summary = "Previsualizar plantilla de boleta", description = "Devuelve la estructura de previsualización")
    @ApiResponses({ @ApiResponse(responseCode = "200", description = "OK") })
    @GetMapping("/{id}/preview")
    public ResponseEntity<EstructuraBoleta> preview(
            @Parameter(description = "ID de la plantilla", required = true)
            @PathVariable Long id) {
        return ResponseEntity.ok(service.previsualizarPlantilla(id));
    }
}