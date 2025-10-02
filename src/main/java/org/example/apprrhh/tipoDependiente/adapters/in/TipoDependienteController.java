package org.example.apprrhh.tipoDependiente.adapters.in;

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
import org.example.apprrhh.tipoDependiente.application.TipoDependienteService;
import org.example.apprrhh.tipoDependiente.application.dto.TipoDependienteDTO;
import org.example.apprrhh.tipoDependiente.application.dto.TipoDependienteRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/api/tipo-dependientes")
@RequiredArgsConstructor
@Tag(name = "TipoDependiente", description = "Operaciones sobre tipos de dependiente")
@SecurityRequirement(name = "bearerAuth")
@PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
public class TipoDependienteController {

    private final TipoDependienteService service;

    @Operation(summary = "Crear tipo de dependiente", description = "Crea un nuevo tipo de dependiente.")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Creado exitosamente"),
        @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
        @ApiResponse(responseCode = "401", description = "No autorizado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @PostMapping
    public ResponseEntity<TipoDependienteDTO> create(
            @RequestBody(description = "Datos del tipo de dependiente a crear",
                required = true,
                content = @Content(schema = @Schema(implementation = TipoDependienteRequest.class)))
            @org.springframework.web.bind.annotation.RequestBody TipoDependienteRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(request));
    }

    @Operation(summary = "Actualizar tipo de dependiente", description = "Actualiza un tipo de dependiente existente.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Actualizado exitosamente"),
        @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
        @ApiResponse(responseCode = "401", description = "No autorizado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "404", description = "No encontrado"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @PutMapping("/{id}")
    public ResponseEntity<TipoDependienteDTO> update(
            @Parameter(description = "Identificador del tipo de dependiente a actualizar", required = true, example = "1")
            @PathVariable Long id,
            @RequestBody(description = "Datos del tipo de dependiente a actualizar",
                required = true,
                content = @Content(schema = @Schema(implementation = TipoDependienteRequest.class)))
            @org.springframework.web.bind.annotation.RequestBody TipoDependienteRequest request) {
        return ResponseEntity.ok(service.update(id, request));
    }

    @Operation(summary = "Listar tipos de dependiente", description = "Lista todos los tipos de dependiente paginados.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "OK"),
        @ApiResponse(responseCode = "401", description = "No autorizado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @GetMapping
    public ResponseEntity<Page<TipoDependienteDTO>> listAll(
            @Parameter(description = "Parámetros de paginación") Pageable pageable) {
        return ResponseEntity.ok(service.listAll(pageable));
    }

    @Operation(summary = "Eliminar tipo de dependiente", description = "Elimina un tipo de dependiente por su identificador.")
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Eliminado exitosamente"),
        @ApiResponse(responseCode = "401", description = "No autorizado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "404", description = "No encontrado"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @Parameter(description = "Identificador del tipo de dependiente a eliminar", required = true, example = "1")
            @PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}