package org.example.apprrhh.comprobanteContable.adapters.in;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.apprrhh.comprobanteContable.application.ComprobanteContableService;
import org.example.apprrhh.comprobanteContable.application.dto.ComprobanteContableDTO;
import org.example.apprrhh.comprobanteContable.application.dto.ComprobanteContableRequest;
import org.example.apprrhh.comprobanteContable.domain.EstadoComprobante;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/comprobante-contable")
@RequiredArgsConstructor
@PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
public class ComprobanteContableController {

    private final ComprobanteContableService service;

    @Operation(summary = "Crear comprobante contable", description = "Crea un nuevo comprobante contable.", security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Comprobante creado", content = @Content(schema = @Schema(implementation = ComprobanteContableDTO.class))),
        @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @PostMapping
    public ResponseEntity<ComprobanteContableDTO> crear(@Valid @RequestBody ComprobanteContableRequest request) {
        return ResponseEntity.ok(service.crear(request));
    }

    @Operation(summary = "Actualizar comprobante contable", description = "Actualiza un comprobante contable existente.", security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Comprobante actualizado", content = @Content(schema = @Schema(implementation = ComprobanteContableDTO.class))),
        @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "404", description = "No encontrado"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @PutMapping("/{id}")
    public ResponseEntity<ComprobanteContableDTO> actualizar(@PathVariable Long id,
                                                             @Valid @RequestBody ComprobanteContableRequest request) {
        return ResponseEntity.ok(service.actualizar(id, request));
    }

    @Operation(summary = "Eliminar comprobante contable", description = "Elimina un comprobante contable por su ID.", security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Eliminado correctamente"),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "404", description = "No encontrado"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        service.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Listar comprobantes contables", description = "Lista todos los comprobantes contables paginados.", security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Listado paginado", content = @Content(schema = @Schema(implementation = ComprobanteContableDTO.class))),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @GetMapping
    public ResponseEntity<Page<ComprobanteContableDTO>> listar(Pageable pageable) {
        return ResponseEntity.ok(service.listar(pageable));
    }

    @Operation(summary = "Filtrar comprobantes por estado", description = "Filtra comprobantes contables por estado.", security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Listado paginado", content = @Content(schema = @Schema(implementation = ComprobanteContableDTO.class))),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "404", description = "No encontrado"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @GetMapping("/estado/{estado}")
    public ResponseEntity<Page<ComprobanteContableDTO>> filtrarPorEstado(@PathVariable EstadoComprobante estado,
                                                                         Pageable pageable) {
        return ResponseEntity.ok(service.filtrarPorEstado(estado, pageable));
    }

    @Operation(summary = "Filtrar comprobantes por fecha", description = "Filtra comprobantes contables por rango de fechas.", security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Listado paginado", content = @Content(schema = @Schema(implementation = ComprobanteContableDTO.class))),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @GetMapping("/fecha")
    public ResponseEntity<Page<ComprobanteContableDTO>> filtrarPorFecha(
            @RequestParam LocalDate desde,
            @RequestParam LocalDate hasta,
            Pageable pageable) {
        return ResponseEntity.ok(service.filtrarPorFecha(desde, hasta, pageable));
    }

    @Operation(summary = "Obtener comprobantes por nómina", description = "Obtiene los comprobantes contables asociados a una nómina.", security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Listado paginado", content = @Content(schema = @Schema(implementation = ComprobanteContableDTO.class))),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "404", description = "No encontrado"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @GetMapping("/nomina/{idNomina}")
    public ResponseEntity<Page<ComprobanteContableDTO>> obtenerPorNomina(
            @PathVariable Long idNomina,
            @PageableDefault(sort = "fecha", direction = Sort.Direction.DESC) Pageable pageable) {
        return ResponseEntity.ok(service.filtrarPorNomina(idNomina, pageable));
    }

    @Operation(summary = "Revertir comprobante contable", description = "Revierte un comprobante contable a su estado anterior.", security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Comprobante revertido", content = @Content(schema = @Schema(implementation = ComprobanteContableDTO.class))),
        @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "404", description = "No encontrado"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @PostMapping("/{id}/revertir")
    public ResponseEntity<ComprobanteContableDTO> revertir(@PathVariable Long id) {
        return ResponseEntity.ok(service.revertir(id));
    }

    @Operation(summary = "Verificar si el comprobante está balanceado", description = "Verifica si un comprobante contable está balanceado.", security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Estado balanceado", content = @Content(schema = @Schema(implementation = Boolean.class))),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "404", description = "No encontrado"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @GetMapping("/{id}/balanceado")
    public ResponseEntity<Boolean> estaBalanceado(@PathVariable Long id) {
        return ResponseEntity.ok(service.estaBalanceado(id));
    }

    @Operation(summary = "Exportar comprobantes a PDF por nómina", description = "Exporta los comprobantes contables asociados a una nómina en formato PDF.", security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Archivo PDF generado"),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "404", description = "No encontrado"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @GetMapping("/nomina/{idNomina}/pdf")
    public ResponseEntity<byte[]> exportarPdfPorNomina(
            @PathVariable Long idNomina,
            @PageableDefault(size = 50, sort = "fecha", direction = Sort.Direction.ASC) Pageable pageable) {
        byte[] pdf = service.exportarComprobantesPorNomina(idNomina, pageable);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=comprobantes_nomina_" + idNomina + ".pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdf);
    }
}