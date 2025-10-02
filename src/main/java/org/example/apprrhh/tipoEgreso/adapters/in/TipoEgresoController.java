package org.example.apprrhh.tipoEgreso.adapters.in;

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
import org.example.apprrhh.tipoEgreso.application.TipoEgresoService;
import org.example.apprrhh.tipoEgreso.application.dto.TipoEgresoDTO;
import org.example.apprrhh.tipoEgreso.application.dto.TipoEgresoRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/tipo-egreso")
@RequiredArgsConstructor
@Tag(name = "TipoEgreso", description = "Operaciones sobre tipos de egreso")
@SecurityRequirement(name = "bearerAuth")
@PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
public class TipoEgresoController {

    private final TipoEgresoService service;

    @Operation(summary = "Crear tipo de egreso", description = "Crea un nuevo tipo de egreso.")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Creado exitosamente"),
        @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
        @ApiResponse(responseCode = "401", description = "No autorizado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @PostMapping
    public ResponseEntity<TipoEgresoDTO> create(
            @RequestBody(description = "Datos del tipo de egreso a crear",
                required = true,
                content = @Content(schema = @Schema(implementation = TipoEgresoRequest.class)))
            @org.springframework.web.bind.annotation.RequestBody @Valid TipoEgresoRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(req));
    }

    @Operation(summary = "Obtener tipo de egreso por ID", description = "Obtiene un tipo de egreso por su identificador.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "OK"),
        @ApiResponse(responseCode = "401", description = "No autorizado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "404", description = "No encontrado"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @GetMapping("/{id}")
    public ResponseEntity<TipoEgresoDTO> findById(
            @Parameter(description = "Identificador del tipo de egreso", required = true, example = "1")
            @PathVariable Long id) {
        return ResponseEntity.ok(service.findById(id));
    }

    @Operation(summary = "Listar tipos de egreso", description = "Lista todos los tipos de egreso paginados.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "OK"),
        @ApiResponse(responseCode = "401", description = "No autorizado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @GetMapping
    public ResponseEntity<Page<TipoEgresoDTO>> findAll(
            @Parameter(description = "Parámetros de paginación") Pageable pageable) {
        return ResponseEntity.ok(service.findAll(pageable));
    }

    @Operation(summary = "Actualizar tipo de egreso", description = "Actualiza un tipo de egreso existente.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Actualizado exitosamente"),
        @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
        @ApiResponse(responseCode = "401", description = "No autorizado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "404", description = "No encontrado"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @PutMapping("/{id}")
    public ResponseEntity<TipoEgresoDTO> update(
            @Parameter(description = "Identificador del tipo de egreso a actualizar", required = true, example = "1")
            @PathVariable Long id,
            @RequestBody(description = "Datos del tipo de egreso a actualizar",
                required = true,
                content = @Content(schema = @Schema(implementation = TipoEgresoRequest.class)))
            @org.springframework.web.bind.annotation.RequestBody @Valid TipoEgresoRequest req) {
        return ResponseEntity.ok(service.update(id, req));
    }

    @Operation(summary = "Eliminar tipo de egreso", description = "Elimina un tipo de egreso por su identificador.")
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Eliminado exitosamente"),
        @ApiResponse(responseCode = "401", description = "No autorizado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "404", description = "No encontrado"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @Parameter(description = "Identificador del tipo de egreso a eliminar", required = true, example = "1")
            @PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}