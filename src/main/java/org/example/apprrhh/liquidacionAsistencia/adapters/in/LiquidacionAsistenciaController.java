package org.example.apprrhh.liquidacionAsistencia.adapters.in;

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
import org.example.apprrhh.liquidacionAsistencia.application.LiquidacionAsistenciaService;
import org.example.apprrhh.liquidacionAsistencia.application.dto.LiquidacionAsistenciaDTO;
import org.example.apprrhh.liquidacionAsistencia.application.dto.LiquidacionAsistenciaRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;
import java.time.LocalDate;


@RestController
@RequestMapping("/api/liquidaciones")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "LiquidacionAsistencia", description = "Gestión de liquidaciones de asistencia")
@PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
public class LiquidacionAsistenciaController {

    private final LiquidacionAsistenciaService service;

    @Operation(summary = "Crear liquidación", description = "Crea una nueva liquidación de asistencia")
    @ApiResponses({ @ApiResponse(responseCode = "201", description = "Creada"),@ApiResponse(responseCode = "400", description = "Solicitud inválida"),
            @ApiResponse(responseCode = "401", description = "No autenticado"),
            @ApiResponse(responseCode = "403", description = "Prohibido"),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor") })
    @PostMapping
    public ResponseEntity<LiquidacionAsistenciaDTO> crear(
            @RequestBody(description = "Datos de la liquidación",
                required = true,
                content = @Content(schema = @Schema(implementation = LiquidacionAsistenciaRequest.class)))
            @org.springframework.web.bind.annotation.RequestBody @Valid LiquidacionAsistenciaRequest request) {
        return ResponseEntity.ok(service.crear(request));
    }

    @Operation(summary = "Listar liquidaciones", description = "Lista paginada de liquidaciones")
    @ApiResponses({ @ApiResponse(responseCode = "200", description = "OK"),
            @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
            @ApiResponse(responseCode = "401", description = "No autenticado"),
            @ApiResponse(responseCode = "403", description = "Prohibido"),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor")})
    @GetMapping
    public ResponseEntity<Page<LiquidacionAsistenciaDTO>> obtenerTodos(
            @Parameter(description = "Parámetros de paginación") Pageable pageable) {
        return ResponseEntity.ok(service.obtenerTodos(pageable));
    }

    @Operation(summary = "Obtener liquidación", description = "Obtiene una liquidación por ID")
    @ApiResponses({ @ApiResponse(responseCode = "200", description = "OK"), @ApiResponse(responseCode = "404", description = "No encontrada"),
            @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
            @ApiResponse(responseCode = "401", description = "No autenticado"),
            @ApiResponse(responseCode = "403", description = "Prohibido"),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor")})
    @GetMapping("/{id}")
    public ResponseEntity<LiquidacionAsistenciaDTO> obtenerPorId(
            @Parameter(description = "ID de la liquidación", required = true) @PathVariable Long id) {
        return ResponseEntity.ok(service.obtenerPorId(id));
    }

    @Operation(summary = "Actualizar liquidación", description = "Actualiza una liquidación existente")
    @ApiResponses({ @ApiResponse(responseCode = "200", description = "Actualizada"), @ApiResponse(responseCode = "404", description = "No encontrada"),
            @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
            @ApiResponse(responseCode = "401", description = "No autenticado"),
            @ApiResponse(responseCode = "403", description = "Prohibido"),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor")})
    @PutMapping("/{id}")
    public ResponseEntity<LiquidacionAsistenciaDTO> actualizar(
            @Parameter(description = "ID de la liquidación", required = true) @PathVariable Long id,
            @RequestBody(description = "Datos de la liquidación",
                required = true,
                content = @Content(schema = @Schema(implementation = LiquidacionAsistenciaRequest.class)))
            @org.springframework.web.bind.annotation.RequestBody @Valid LiquidacionAsistenciaRequest request) {
        return ResponseEntity.ok(service.actualizar(id, request));
    }

    @Operation(summary = "Eliminar liquidación", description = "Elimina una liquidación por ID")
    @ApiResponses({ @ApiResponse(responseCode = "204", description = "Eliminada"),
            @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
            @ApiResponse(responseCode = "401", description = "No autenticado"),
            @ApiResponse(responseCode = "403", description = "Prohibido"),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor")})
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(
            @Parameter(description = "ID de la liquidación", required = true) @PathVariable Long id) {
        service.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Buscar por fecha", description = "Busca liquidaciones por fecha exacta")
    @ApiResponses({ @ApiResponse(responseCode = "200", description = "OK"),
            @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
            @ApiResponse(responseCode = "401", description = "No autenticado"),
            @ApiResponse(responseCode = "403", description = "Prohibido"),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor")})
    @GetMapping("/buscar")
    public ResponseEntity<Page<LiquidacionAsistenciaDTO>> buscarPorFecha(
            @Parameter(description = "Fecha (YYYY-MM-DD)", required = true) @RequestParam("fecha") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha,
            @Parameter(description = "Parámetros de paginación") Pageable pageable) {
        return ResponseEntity.ok(service.buscarPorFecha(fecha, pageable));
    }
}