package org.example.apprrhh.asientoContable.adapters.in;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import lombok.RequiredArgsConstructor;
import org.example.apprrhh.asientoContable.application.AsientoContableService;
import org.example.apprrhh.asientoContable.application.dto.AsientoContableDTO;
import org.example.apprrhh.asientoContable.application.dto.AsientoContableRequest;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/asiento-contable")
@RequiredArgsConstructor
@PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
public class AsientoContableController {

        private final AsientoContableService service;

        @Operation(summary = "Crear asiento contable", description = "Crea un nuevo asiento contable.", security = @SecurityRequirement(name = "bearerAuth"))
        @ApiResponses({
                        @ApiResponse(responseCode = "201", description = "Asiento creado", content = @Content(schema = @Schema(implementation = AsientoContableDTO.class))),
                        @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
                        @ApiResponse(responseCode = "401", description = "No autenticado"),
                        @ApiResponse(responseCode = "403", description = "Prohibido"),
                        @ApiResponse(responseCode = "404", description = "No encontrado"),
                        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
        })
        @PostMapping
        public ResponseEntity<AsientoContableDTO> crear(@RequestBody AsientoContableRequest request) {
                return new ResponseEntity<>(service.crear(request), HttpStatus.CREATED);
        }

        @Operation(summary = "Listar todos los asientos", description = "Lista todos los asientos contables paginados.", security = @SecurityRequirement(name = "bearerAuth"))
        @ApiResponses({
                        @ApiResponse(responseCode = "200", description = "Listado paginado", content = @Content(schema = @Schema(implementation = AsientoContableDTO.class))),
                        @ApiResponse(responseCode = "401", description = "No autenticado"),
                        @ApiResponse(responseCode = "403", description = "Prohibido"),
                        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
        })
        @GetMapping
        public ResponseEntity<Page<AsientoContableDTO>> listarTodos(Pageable pageable) {
                return ResponseEntity.ok(service.listarTodos(pageable));
        }

        @Operation(summary = "Actualizar asiento contable", description = "Actualiza un asiento contable existente.", security = @SecurityRequirement(name = "bearerAuth"))
        @ApiResponses({
                        @ApiResponse(responseCode = "200", description = "Actualizado correctamente", content = @Content(schema = @Schema(implementation = AsientoContableDTO.class))),
                        @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
                        @ApiResponse(responseCode = "401", description = "No autenticado"),
                        @ApiResponse(responseCode = "403", description = "Prohibido"),
                        @ApiResponse(responseCode = "404", description = "No encontrado"),
                        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
        })
        @PutMapping("/{id}")
        public ResponseEntity<AsientoContableDTO> actualizar(@PathVariable Long id,
                        @RequestBody AsientoContableRequest request) {
                return ResponseEntity.ok(service.actualizar(id, request));
        }

        @Operation(summary = "Obtener asiento contable por ID", description = "Obtiene un asiento contable por su ID.", security = @SecurityRequirement(name = "bearerAuth"))
        @ApiResponses({
                        @ApiResponse(responseCode = "200", description = "Asiento encontrado", content = @Content(schema = @Schema(implementation = AsientoContableDTO.class))),
                        @ApiResponse(responseCode = "401", description = "No autenticado"),
                        @ApiResponse(responseCode = "403", description = "Prohibido"),
                        @ApiResponse(responseCode = "404", description = "No encontrado"),
                        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
        })
        @GetMapping("/{id}")
        public ResponseEntity<AsientoContableDTO> obtener(@PathVariable Long id) {
                return ResponseEntity.ok(service.obtenerPorId(id));
        }

        @Operation(summary = "Eliminar asiento contable", description = "Elimina un asiento contable por su ID.", security = @SecurityRequirement(name = "bearerAuth"))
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

        @Operation(summary = "Listar asientos por comprobante", description = "Lista asientos contables por ID de comprobante.", security = @SecurityRequirement(name = "bearerAuth"))
        @ApiResponses({
                        @ApiResponse(responseCode = "200", description = "Listado paginado", content = @Content(schema = @Schema(implementation = AsientoContableDTO.class))),
                        @ApiResponse(responseCode = "401", description = "No autenticado"),
                        @ApiResponse(responseCode = "403", description = "Prohibido"),
                        @ApiResponse(responseCode = "404", description = "No encontrado"),
                        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
        })
        @GetMapping("/comprobante/{idComprobante}")
        public ResponseEntity<Page<AsientoContableDTO>> listarPorComprobante(@PathVariable Long idComprobante,
                        Pageable pageable) {
                return ResponseEntity.ok(service.listarPorComprobante(idComprobante, pageable));
        }

        @Operation(summary = "Exportar asientos a PDF", description = "Exporta los asientos contables de un comprobante a PDF.", security = @SecurityRequirement(name = "bearerAuth"))
        @ApiResponses({
                        @ApiResponse(responseCode = "200", description = "PDF generado", content = @Content(mediaType = "application/pdf")),
                        @ApiResponse(responseCode = "401", description = "No autenticado"),
                        @ApiResponse(responseCode = "403", description = "Prohibido"),
                        @ApiResponse(responseCode = "404", description = "No encontrado"),
                        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
        })
        @GetMapping("/comprobante/{idComprobante}/exportar-pdf")
        public ResponseEntity<ByteArrayResource> exportarPdf(@PathVariable Long idComprobante,
                        Pageable pageable) {
                byte[] pdf = service.exportarPdfPorComprobante(idComprobante, pageable);
                var resource = new ByteArrayResource(pdf);
                return ResponseEntity.ok()
                                .contentType(MediaType.APPLICATION_PDF)
                                .header(HttpHeaders.CONTENT_DISPOSITION,
                                                "inline; filename=\"comprobante-" + idComprobante + "-asientos.pdf\"")
                                .contentLength(pdf.length)
                                .body(resource);
        }
}