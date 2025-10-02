package org.example.apprrhh.politicaVacaciones.adapters.in;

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
import org.example.apprrhh.politicaVacaciones.application.PoliticaVacacionesService;
import org.example.apprrhh.politicaVacaciones.application.dto.PoliticaVacacionesDTO;
import org.example.apprrhh.politicaVacaciones.application.dto.PoliticaVacacionesRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/api/politica-vacaciones")
@RequiredArgsConstructor
@Tag(name = "PoliticasVacaciones", description = "Gestión de políticas de vacaciones")
@SecurityRequirement(name = "bearerAuth")
@PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
public class PoliticaVacacionesController {
    private final PoliticaVacacionesService politicaService;

    @Operation(summary = "Listar políticas", description = "Lista paginada de políticas")
    @ApiResponses({ @ApiResponse(responseCode = "200", description = "OK") })
    @GetMapping
    public ResponseEntity<Page<PoliticaVacacionesDTO>> getAll(
            @Parameter(description = "Parámetros de paginación") Pageable pageable) {
        return ResponseEntity.ok( politicaService.findAll(pageable));
    }

    @Operation(summary = "Obtener política", description = "Obtiene una política por ID")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "OK"),
        @ApiResponse(responseCode = "404", description = "No encontrada")
    })
    @GetMapping("/{id}")
    public ResponseEntity<PoliticaVacacionesDTO> getById(
            @Parameter(description = "ID de la política", required = true)
            @PathVariable Long id) {
        return politicaService.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @Operation(summary = "Crear política", description = "Crea una nueva política de vacaciones")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Creada"),
        @ApiResponse(responseCode = "400", description = "Solicitud inválida")
    })
    @PostMapping
    public ResponseEntity<PoliticaVacacionesDTO> create(
            @RequestBody(description = "Datos de la política",
                required = true,
                content = @Content(schema = @Schema(implementation = PoliticaVacacionesRequest.class)))
            @org.springframework.web.bind.annotation.RequestBody @Valid PoliticaVacacionesRequest request) {
        PoliticaVacacionesDTO nuevaPolitica = politicaService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(nuevaPolitica);
    }

    @Operation(summary = "Actualizar política", description = "Actualiza una política existente")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Actualizada"),
        @ApiResponse(responseCode = "404", description = "No encontrada")
    })
    @PutMapping("/{id}")
    public ResponseEntity<PoliticaVacacionesDTO> update(
            @Parameter(description = "ID de la política a actualizar", required = true)
            @PathVariable Long id,
            @RequestBody(description = "Datos de la política",
                required = true,
                content = @Content(schema = @Schema(implementation = PoliticaVacacionesRequest.class)))
            @org.springframework.web.bind.annotation.RequestBody @Valid PoliticaVacacionesRequest request) {
        return politicaService.update(id, request)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @Operation(summary = "Eliminar política", description = "Elimina una política por ID")
    @ApiResponses({ @ApiResponse(responseCode = "204", description = "Eliminada") })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @Parameter(description = "ID de la política a eliminar", required = true)
            @PathVariable Long id) {
        politicaService.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}