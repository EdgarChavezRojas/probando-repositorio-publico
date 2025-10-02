package org.example.apprrhh.tipoSalida.adapters.in;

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
import org.example.apprrhh.tipoSalida.application.TipoSalidaService;
import org.example.apprrhh.tipoSalida.application.dto.TipoSalidaDTO;
import org.example.apprrhh.tipoSalida.application.dto.TipoSalidaRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/tipo-salida")
@RequiredArgsConstructor
@Tag(name = "TipoSalida", description = "Operaciones sobre tipos de salida")
@SecurityRequirement(name = "bearerAuth")
@PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
public class TipoSalidaController {

    private final TipoSalidaService service;

    @Operation(summary = "Crear tipo de salida", description = "Crea un nuevo tipo de salida")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Creado"),
        @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
        @ApiResponse(responseCode = "401", description = "No autorizado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @PostMapping
    public ResponseEntity<TipoSalidaDTO> create(
            @RequestBody(description = "Datos del tipo de salida a crear",
                required = true,
                content = @Content(schema = @Schema(implementation = TipoSalidaRequest.class)))
            @org.springframework.web.bind.annotation.RequestBody @Valid TipoSalidaRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(req));
    }

    @Operation(summary = "Obtener tipo de salida", description = "Obtiene un tipo de salida por ID")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "OK"),
        @ApiResponse(responseCode = "404", description = "No encontrado")
    })
    @GetMapping("/{id}")
    public ResponseEntity<TipoSalidaDTO> findById(
            @Parameter(description = "Identificador del tipo de salida", required = true, example = "1")
            @PathVariable Long id) {
        return ResponseEntity.ok(service.findById(id));
    }

    @Operation(summary = "Listar tipos de salida", description = "Lista paginada de tipos de salida")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "OK")
    })
    @GetMapping
    public ResponseEntity<Page<TipoSalidaDTO>> findAll(
            @Parameter(description = "Parámetros de paginación") Pageable pageable) {
        return ResponseEntity.ok(service.findAll(pageable));
    }

    @Operation(summary = "Actualizar tipo de salida", description = "Actualiza un tipo de salida existente")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Actualizado"),
        @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
        @ApiResponse(responseCode = "404", description = "No encontrado")
    })
    @PutMapping("/{id}")
    public ResponseEntity<TipoSalidaDTO> update(
            @Parameter(description = "Identificador del tipo de salida a actualizar", required = true, example = "1")
            @PathVariable Long id,
            @RequestBody(description = "Datos del tipo de salida a actualizar",
                required = true,
                content = @Content(schema = @Schema(implementation = TipoSalidaRequest.class)))
            @org.springframework.web.bind.annotation.RequestBody @Valid TipoSalidaRequest req) {
        return ResponseEntity.ok(service.update(id, req));
    }

    @Operation(summary = "Eliminar tipo de salida", description = "Elimina un tipo de salida por ID")
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Eliminado"),
        @ApiResponse(responseCode = "404", description = "No encontrado")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @Parameter(description = "Identificador del tipo de salida a eliminar", required = true, example = "1")
            @PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}