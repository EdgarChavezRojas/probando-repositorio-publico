package org.example.apprrhh.boletaIngreso.adapters.in;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.apprrhh.boletaIngreso.application.BoletaIngresoService;
import org.example.apprrhh.boletaIngreso.application.dto.BoletaIngresoDTO;
import org.example.apprrhh.boletaIngreso.application.dto.BoletaIngresoRequest;
import org.example.apprrhh.boletaIngreso.domain.BoletaIngreso;
import org.example.apprrhh.boletaIngreso.domain.BoletaIngresoId;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@RestController
@RequestMapping("/api/boleta-ingreso")
@RequiredArgsConstructor
@PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
public class BoletaIngresoController {

    private final BoletaIngresoService service;

    @Operation(summary = "Crear boleta ingreso", description = "Crea una nueva boleta ingreso.",
            security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Boleta ingreso creada", content = @Content(schema = @Schema(implementation = BoletaIngresoDTO.class))),
        @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @PostMapping
    public ResponseEntity<BoletaIngresoDTO> crear(@Valid @RequestBody BoletaIngresoRequest request) {
        return ResponseEntity.ok(service.create(request));
    }

    @Operation(summary = "Obtener boleta ingreso por ID", description = "Obtiene una boleta ingreso por ID de boleta e ingreso.",security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Boleta ingreso encontrada", content = @Content(schema = @Schema(implementation = BoletaIngresoDTO.class))),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "404", description = "No encontrado"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @GetMapping("/{boletaId}/{ingresoId}")
    public ResponseEntity<BoletaIngresoDTO> obtenerPorId(
            @PathVariable Long boletaId,
            @PathVariable Long ingresoId
    ) {
        BoletaIngresoId id = new BoletaIngresoId(boletaId, ingresoId);
        return ResponseEntity.ok(service.getById(id));
    }

    @Operation(summary = "Listar boletas ingreso", description = "Lista todas las boletas ingreso paginadas.",
            security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Listado paginado", content = @Content(schema = @Schema(implementation = BoletaIngresoDTO.class))),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @GetMapping
    public ResponseEntity<Page<BoletaIngresoDTO>> listar(
            Pageable pageable
    ) {
        return ResponseEntity.ok(service.getAll(pageable));
    }

    @Operation(summary = "Listar boletas ingreso por boleta", description = "Lista boletas ingreso por ID de boleta.",
            security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Listado paginado", content = @Content(schema = @Schema(implementation = BoletaIngresoDTO.class))),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "404", description = "No encontrado"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @GetMapping("/boleta/{idBoleta}")
    public ResponseEntity<Page<BoletaIngresoDTO>> listarPorBoleta(
            @PathVariable Long idBoleta,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        return ResponseEntity.ok(service.getByBoleta(idBoleta, PageRequest.of(page, size)));
    }

    @Operation(summary = "Listar boletas ingreso por ingreso", description = "Lista boletas ingreso por ID de ingreso.",security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Listado paginado", content = @Content(schema = @Schema(implementation = BoletaIngresoDTO.class))),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "404", description = "No encontrado"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @GetMapping("/ingreso/{idIngreso}")
    public ResponseEntity<Page<BoletaIngresoDTO>> listarPorIngreso(
            @PathVariable Long idIngreso,
            Pageable pageable
    ) {
        return ResponseEntity.ok(service.getByIngreso(idIngreso, pageable));
    }

    @Operation(summary = "Eliminar boleta ingreso", description = "Elimina una boleta ingreso por ID de boleta e ingreso.",
            security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Eliminado correctamente"),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "404", description = "No encontrado"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @DeleteMapping("/{boletaId}/{ingresoId}")
    public ResponseEntity<Void> eliminar(
            @PathVariable Long boletaId,
            @PathVariable Long ingresoId
    ) {
        BoletaIngresoId id = new BoletaIngresoId(boletaId, ingresoId);
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Consolidado por boleta", description = "Obtiene el consolidado de ingresos por boleta.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Consolidado obtenido", content = @Content(schema = @Schema(implementation = BigDecimal.class))),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "404", description = "No encontrado"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @GetMapping("/consolidado/boleta/{idBoleta}")
    public ResponseEntity<BigDecimal> consolidadoPorBoleta(@PathVariable Long idBoleta) {
        return ResponseEntity.ok(service.obtenerConsolidadoPorBoleta(idBoleta));
    }

    @Operation(summary = "Consolidado por ingreso", description = "Obtiene el consolidado de ingresos por ingreso.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Consolidado obtenido", content = @Content(schema = @Schema(implementation = BigDecimal.class))),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "404", description = "No encontrado"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @GetMapping("/consolidado/ingreso/{idIngreso}")
    public ResponseEntity<BigDecimal> consolidadoPorIngreso(@PathVariable Long idIngreso) {
        return ResponseEntity.ok(service.obtenerConsolidadoPorIngreso(idIngreso));
    }

    @Operation(summary = "Buscar boletas ingreso por monto", description = "Busca boletas ingreso por rango de monto.", security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Listado paginado", content = @Content(schema = @Schema(implementation = BoletaIngreso.class))),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @GetMapping("/filtro/monto")
    public ResponseEntity<Page<BoletaIngresoDTO>> buscarPorMonto(
            @RequestParam BigDecimal min,
            @RequestParam BigDecimal max,
            Pageable pageable) {
        return ResponseEntity.ok(service.buscarPorMonto(min, max, pageable));
    }

    @Operation(summary = "Buscar boletas ingreso por periodo", description = "Busca boletas ingreso por rango de fechas.", security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Listado paginado", content = @Content(schema = @Schema(implementation = BoletaIngreso.class))),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @GetMapping("/filtro/periodo")
    public ResponseEntity<Page<BoletaIngresoDTO>> buscarPorPeriodo(
            @RequestParam LocalDate desde,
            @RequestParam LocalDate hasta,
            Pageable pageable) {
        return ResponseEntity.ok(service.buscarPorPeriodo(desde, hasta, pageable));
    }

    @Operation(summary = "Buscar boletas ingreso por sucursal", description = "Busca boletas ingreso por sucursal.", security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Listado paginado", content = @Content(schema = @Schema(implementation = BoletaIngresoDTO.class))),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @GetMapping("/filtro/sucursal/{idSucursal}")
    public ResponseEntity<Page<BoletaIngresoDTO>> buscarPorSucursal(
            @PathVariable Long idSucursal,
            Pageable pageable) {
        return ResponseEntity.ok(service.buscarPorSucursal(idSucursal, pageable));
    }

    @Operation(summary = "Exportar boleta ingreso a PDF", description = "Exporta una boleta ingreso a PDF.", security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "PDF generado", content = @Content(mediaType = "application/pdf")),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "404", description = "No encontrado"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @GetMapping("/{idBoleta}/pdf")
    public ResponseEntity<byte[]> exportPdf(@PathVariable Long idBoleta) {
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=boleta_ingresos.pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(service.exportarBoletaIngresosPdf(idBoleta));
    }

    @Operation(summary = "Actualizar boleta ingreso", description = "Actualiza una boleta ingreso existente.", security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Boleta ingreso actualizada", content = @Content(schema = @Schema(implementation = BoletaIngresoDTO.class))),
        @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "404", description = "No encontrado"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @PutMapping("/{boletaId}/{ingresoId}")
    public ResponseEntity<BoletaIngresoDTO> actualizar(
            @PathVariable Long boletaId,
            @PathVariable Long ingresoId,
            @Valid @RequestBody BoletaIngresoRequest request) {
        return ResponseEntity.ok(service.update(new BoletaIngresoId(boletaId, ingresoId), request));
    }
}

