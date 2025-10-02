package org.example.apprrhh.TipoPago.adapters.in;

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
import org.example.apprrhh.TipoPago.application.TipoPagoService;
import org.example.apprrhh.TipoPago.application.dto.TipoPagoDTO;
import org.example.apprrhh.TipoPago.application.dto.TipoPagoRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tipo-pago")
@RequiredArgsConstructor
@Tag(name = "TipoPago", description = "Operaciones sobre tipos de pago")
@SecurityRequirement(name = "bearerAuth")
@PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
public class TipoPagoController {
    private final TipoPagoService tipoPagoService;

    @Operation(summary = "Listar tipos de pago", description = "Lista todos los tipos de pago paginados.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "OK"),
        @ApiResponse(responseCode = "401", description = "No autorizado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @GetMapping
    public ResponseEntity<Page<TipoPagoDTO>> getAll(
            @Parameter(description = "Parámetros de paginación") Pageable pageable) {
        return ResponseEntity.ok( tipoPagoService.findAll(pageable));
    }

    @Operation(summary = "Obtener tipo de pago por ID", description = "Obtiene un tipo de pago por su identificador.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "OK"),
        @ApiResponse(responseCode = "401", description = "No autorizado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "404", description = "No encontrado"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @GetMapping("/{id}")
    public ResponseEntity<TipoPagoDTO> getById(
            @Parameter(description = "Identificador del tipo de pago", required = true, example = "1")
            @PathVariable Long id) {
        return tipoPagoService.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @Operation(summary = "Crear tipo de pago", description = "Crea un nuevo tipo de pago.")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Creado exitosamente"),
        @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
        @ApiResponse(responseCode = "401", description = "No autorizado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @PostMapping
    public ResponseEntity<TipoPagoDTO> create(
            @RequestBody(description = "Datos del tipo de pago a crear",
                required = true,
                content = @Content(schema = @Schema(implementation = TipoPagoRequest.class)))
            @org.springframework.web.bind.annotation.RequestBody @Valid TipoPagoRequest request) {
        TipoPagoDTO nuevoTipoPago = tipoPagoService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(nuevoTipoPago);
    }

    @Operation(summary = "Actualizar tipo de pago", description = "Actualiza un tipo de pago existente.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Actualizado exitosamente"),
        @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
        @ApiResponse(responseCode = "401", description = "No autorizado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "404", description = "No encontrado"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @PutMapping("/{id}")
    public ResponseEntity<TipoPagoDTO> update(
            @Parameter(description = "Identificador del tipo de pago a actualizar", required = true, example = "1")
            @PathVariable Long id,
            @RequestBody(description = "Datos del tipo de pago a actualizar",
                required = true,
                content = @Content(schema = @Schema(implementation = TipoPagoRequest.class)))
            @org.springframework.web.bind.annotation.RequestBody @Valid TipoPagoRequest request) {
        return tipoPagoService.update(id, request)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @Operation(summary = "Eliminar tipo de pago", description = "Elimina un tipo de pago por su identificador.")
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Eliminado exitosamente"),
        @ApiResponse(responseCode = "401", description = "No autorizado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "404", description = "No encontrado"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @Parameter(description = "Identificador del tipo de pago a eliminar", required = true, example = "1")
            @PathVariable Long id) {
        tipoPagoService.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}