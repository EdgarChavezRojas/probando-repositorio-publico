package org.example.apprrhh.boletaEgreso.adapters.in;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.apprrhh.boletaEgreso.application.BoletaEgresoService;
import org.example.apprrhh.boletaEgreso.application.dto.BoletaEgresoDTO;
import org.example.apprrhh.boletaEgreso.application.dto.BoletaEgresoRequest;
import org.example.apprrhh.egresoEmpleado.application.dto.ConsolidadoEgresoDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/boleta-egreso")
@RequiredArgsConstructor
@PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
public class BoletaEgresoController {

    private final BoletaEgresoService service;

    @Operation(summary = "Crear boleta egreso", description = "Crea una nueva boleta egreso.",
            security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Boleta egreso creada", content = @Content(schema = @Schema(implementation = BoletaEgresoDTO.class))),
        @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @PostMapping
    public ResponseEntity<BoletaEgresoDTO> crear(@RequestBody @Valid BoletaEgresoRequest request) {
        return ResponseEntity.ok(service.crear(request));
    }

    @Operation(summary = "Obtener boletas egreso por boleta", description = "Obtiene boletas egreso por ID de boleta.",
            security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Listado paginado", content = @Content(schema = @Schema(implementation = BoletaEgresoDTO.class))),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "404", description = "No encontrado"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @GetMapping("/boleta/{idBoleta}")
    public ResponseEntity<Page<BoletaEgresoDTO>> obtenerPorBoleta(
            @PathVariable Long idBoleta, Pageable pageable) {
        return ResponseEntity.ok(service.obtenerPorBoleta(idBoleta, pageable));
    }

    @Operation(summary = "Obtener boletas egreso por egreso", description = "Obtiene boletas egreso por ID de egreso.",
            security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Listado paginado", content = @Content(schema = @Schema(implementation = BoletaEgresoDTO.class))),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "404", description = "No encontrado"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @GetMapping("/egreso/{idEgreso}")
    public ResponseEntity<Page<BoletaEgresoDTO>> obtenerPorEgreso(
            @PathVariable Long idEgreso, Pageable pageable) {
        return ResponseEntity.ok(service.obtenerPorEgreso(idEgreso, pageable));
    }

    @Operation(summary = "Buscar boleta egreso por ID", description = "Busca una boleta egreso por ID de boleta y egreso.",
            security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Boleta egreso encontrada", content = @Content(schema = @Schema(implementation = BoletaEgresoDTO.class))),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "404", description = "No encontrado"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @GetMapping("/{idBoleta}/{idEgreso}")
    public ResponseEntity<BoletaEgresoDTO> buscarPorId(@PathVariable Long idBoleta,
                                                       @PathVariable Long idEgreso) {
        return ResponseEntity.ok(service.buscarPorId(idBoleta, idEgreso));
    }

    @Operation(summary = "Listar boletas egreso", description = "Lista todas las boletas egreso paginadas.",
            security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Listado paginado", content = @Content(schema = @Schema(implementation = BoletaEgresoDTO.class))),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @GetMapping
    public ResponseEntity<Page<BoletaEgresoDTO>> listar(Pageable pageable) {
        return ResponseEntity.ok(service.listar(pageable));
    }

    @Operation(summary = "Obtener consolidado de egresos por empleado", description = "Obtiene el consolidado de egresos por ID de empleado.",
            security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Consolidado obtenido", content = @Content(schema = @Schema(implementation = ConsolidadoEgresoDTO.class))),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "404", description = "No encontrado"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @GetMapping("/empleado/{idEmpleado}/consolidado")
    public ResponseEntity<List<ConsolidadoEgresoDTO>> obtenerConsolidadoEmpleado(
            @PathVariable Long idEmpleado) {
        return ResponseEntity.ok(service.obtenerConsolidadoEmpleado(idEmpleado));
    }

    @Operation(summary = "Actualizar boleta egreso", description = "Actualiza una boleta egreso existente.",
            security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Boleta egreso actualizada", content = @Content(schema = @Schema(implementation = BoletaEgresoDTO.class))),
        @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "404", description = "No encontrado"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @PutMapping("/{idBoleta}/{idEgreso}")
    public ResponseEntity<BoletaEgresoDTO> actualizar(@PathVariable Long idBoleta,
                                                      @PathVariable Long idEgreso,
                                                      @RequestParam BigDecimal monto) {
        return ResponseEntity.ok(service.actualizar(idBoleta, idEgreso, monto));
    }

    @Operation(summary = "Eliminar boleta egreso", description = "Elimina una boleta egreso por ID de boleta y egreso.",
            security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Eliminado correctamente"),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "404", description = "No encontrado"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @DeleteMapping("/{idBoleta}/{idEgreso}")
    public ResponseEntity<Void> eliminar(@PathVariable Long idBoleta, @PathVariable Long idEgreso) {
        service.eliminar(idBoleta, idEgreso);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Generar reporte PDF de boleta egreso", description = "Genera un reporte PDF de una boleta egreso.",
            security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Reporte generado", content = @Content(mediaType = "application/pdf")),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "404", description = "No encontrado"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @GetMapping("/boleta/{idBoleta}/reporte")
    public ResponseEntity<byte[]> generarReporte(@PathVariable Long idBoleta) throws IOException {
        byte[] pdf = service.generarReportePorBoleta(idBoleta);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=reporte_egresos.pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdf);
    }
}