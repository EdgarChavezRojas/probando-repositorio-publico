package org.example.apprrhh.tipoContrato.adapters.in;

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
import org.example.apprrhh.tipoContrato.application.TipoContratoService;
import org.example.apprrhh.tipoContrato.application.dto.TipoContratoDTO;
import org.example.apprrhh.tipoContrato.application.dto.TipoContratoRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tipo-contrato")
@RequiredArgsConstructor
@Tag(name = "TipoContrato", description = "Operaciones sobre tipos de contrato")
@SecurityRequirement(name = "bearerAuth")
@PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
public class TipoContratoController {
    private final TipoContratoService tipoContratoService;

    @Operation(summary = "Listar tipos de contrato", description = "Lista todos los tipos de contrato paginados.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "OK"),
        @ApiResponse(responseCode = "401", description = "No autorizado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @GetMapping
    public ResponseEntity<Page<TipoContratoDTO>> getAll(
            @Parameter(description = "Parámetros de paginación") Pageable pageable) {
        return ResponseEntity.ok(tipoContratoService.findAll(pageable));
    }

    @Operation(summary = "Listar todos los tipos de contrato", description = "Lista todos los tipos de contrato sin paginación. Útil para dropdowns.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "OK"),
        @ApiResponse(responseCode = "401", description = "No autorizado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @GetMapping("/all")
    public ResponseEntity<List<TipoContratoDTO>> getAll() {
        return ResponseEntity.ok(tipoContratoService.findAll());
    }

    @Operation(summary = "Obtener tipo de contrato por ID", description = "Obtiene un tipo de contrato por su identificador.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "OK"),
        @ApiResponse(responseCode = "401", description = "No autorizado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "404", description = "No encontrado"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @GetMapping("/{id}")
    public ResponseEntity<TipoContratoDTO> getById(
            @Parameter(description = "Identificador del tipo de contrato", required = true, example = "1")
            @PathVariable Long id) {
        return tipoContratoService.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @Operation(summary = "Crear tipo de contrato", description = "Crea un nuevo tipo de contrato.")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Creado exitosamente"),
        @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
        @ApiResponse(responseCode = "401", description = "No autorizado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @PostMapping
    public ResponseEntity<TipoContratoDTO> create(
            @RequestBody(description = "Datos del tipo de contrato a crear",
                required = true,
                content = @Content(schema = @Schema(implementation = TipoContratoRequest.class)))
            @org.springframework.web.bind.annotation.RequestBody @Valid TipoContratoRequest request) {
        TipoContratoDTO nuevoTipoContrato = tipoContratoService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(nuevoTipoContrato);
    }

    @Operation(summary = "Actualizar tipo de contrato", description = "Actualiza un tipo de contrato existente.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Actualizado exitosamente"),
        @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
        @ApiResponse(responseCode = "401", description = "No autorizado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "404", description = "No encontrado"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @PutMapping("/{id}")
    public ResponseEntity<TipoContratoDTO> update(
            @Parameter(description = "Identificador del tipo de contrato a actualizar", required = true, example = "1")
            @PathVariable Long id,
            @RequestBody(description = "Datos del tipo de contrato a actualizar",
                required = true,
                content = @Content(schema = @Schema(implementation = TipoContratoRequest.class)))
            @org.springframework.web.bind.annotation.RequestBody @Valid TipoContratoRequest request) {
        return tipoContratoService.update(id, request)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @Operation(summary = "Eliminar tipo de contrato", description = "Elimina un tipo de contrato por su identificador.")
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Eliminado exitosamente"),
        @ApiResponse(responseCode = "401", description = "No autorizado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "404", description = "No encontrado"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @Parameter(description = "Identificador del tipo de contrato a eliminar", required = true, example = "1")
            @PathVariable Long id) {
        tipoContratoService.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}