package org.example.apprrhh.liquidacionAsistenciaDetalle.adapters.in;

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
import org.example.apprrhh.liquidacionAsistenciaDetalle.application.LiquidacionAsistenciaDetalleService;
import org.example.apprrhh.liquidacionAsistenciaDetalle.application.dto.ConsolidadoEmpleadoDTO;
import org.example.apprrhh.liquidacionAsistenciaDetalle.application.dto.LiquidacionAsistenciaDetalleDTO;
import org.example.apprrhh.liquidacionAsistenciaDetalle.application.dto.LiquidacionAsistenciaDetalleRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/liquidacion-detalle")
@RequiredArgsConstructor
@Tag(name = "LiquidacionAsistenciaDetalle", description = "Gestión de detalles de liquidación de asistencia")
@SecurityRequirement(name = "bearerAuth")
@PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
public class LiquidacionAsistenciaDetalleController {

    private final LiquidacionAsistenciaDetalleService service;

    @Operation(summary = "Crear detalle", description = "Crea un detalle de liquidación de asistencia")
    @ApiResponses({ @ApiResponse(responseCode = "201", description = "Creado"), @ApiResponse(responseCode = "404", description = "No encontrado"),
            @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
            @ApiResponse(responseCode = "401", description = "No autenticado"),
            @ApiResponse(responseCode = "403", description = "Prohibido"),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor")})
    @PostMapping
    public ResponseEntity<LiquidacionAsistenciaDetalleDTO> crear(
            @RequestBody(description = "Datos del detalle",
                required = true,
                content = @Content(schema = @Schema(implementation = LiquidacionAsistenciaDetalleRequest.class)))
            @org.springframework.web.bind.annotation.RequestBody LiquidacionAsistenciaDetalleRequest request) {
        return ResponseEntity.ok(service.crear(request));
    }

    @Operation(summary = "Actualizar detalle", description = "Actualiza un detalle existente")
    @ApiResponses({ @ApiResponse(responseCode = "200", description = "Actualizado"), @ApiResponse(responseCode = "404", description = "No encontrado"),
            @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
            @ApiResponse(responseCode = "401", description = "No autenticado"),
            @ApiResponse(responseCode = "403", description = "Prohibido"),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor")})
    @PutMapping("/{id}")
    public ResponseEntity<LiquidacionAsistenciaDetalleDTO> actualizar(
            @Parameter(description = "ID del detalle", required = true) @PathVariable Long id,
            @RequestBody(description = "Datos del detalle",
                required = true,
                content = @Content(schema = @Schema(implementation = LiquidacionAsistenciaDetalleRequest.class)))
            @org.springframework.web.bind.annotation.RequestBody LiquidacionAsistenciaDetalleRequest request) {
        return ResponseEntity.ok(service.actualizar(id, request));
    }

    @Operation(summary = "Eliminar detalle", description = "Elimina un detalle por ID")
    @ApiResponses({ @ApiResponse(responseCode = "204", description = "Eliminado"),
            @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
            @ApiResponse(responseCode = "401", description = "No autenticado"),
            @ApiResponse(responseCode = "403", description = "Prohibido"),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor")})
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(
            @Parameter(description = "ID del detalle a eliminar", required = true) @PathVariable Long id) {
        service.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Listar detalles", description = "Lista paginada de detalles")
    @ApiResponses({ @ApiResponse(responseCode = "200", description = "OK"),
            @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
            @ApiResponse(responseCode = "401", description = "No autenticado"),
            @ApiResponse(responseCode = "403", description = "Prohibido"),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor")})
    @GetMapping
    public ResponseEntity<Page<LiquidacionAsistenciaDetalleDTO>> listar(
            @Parameter(description = "Parámetros de paginación") Pageable pageable) {
        return ResponseEntity.ok(service.listar(pageable));
    }

    @Operation(summary = "Listar por empleado", description = "Lista detalles por empleado")
    @ApiResponses({ @ApiResponse(responseCode = "200", description = "OK"),
            @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
            @ApiResponse(responseCode = "401", description = "No autenticado"),
            @ApiResponse(responseCode = "403", description = "Prohibido"),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor")})
    @GetMapping("/empleado/{idEmpleado}")
    public ResponseEntity<Page<LiquidacionAsistenciaDetalleDTO>> listarPorEmpleado(
            @Parameter(description = "ID del empleado", required = true) @PathVariable Long idEmpleado,
            @Parameter(description = "Parámetros de paginación") Pageable pageable) {
        return ResponseEntity.ok(service.listarPorEmpleado(idEmpleado, pageable));
    }

    @Operation(summary = "Consolidado por empleado", description = "Obtiene consolidado de un empleado")
    @ApiResponses({ @ApiResponse(responseCode = "200", description = "OK"),
            @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
            @ApiResponse(responseCode = "401", description = "No autenticado"),
            @ApiResponse(responseCode = "403", description = "Prohibido"),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor")})
    @GetMapping("/empleado/{idEmpleado}/consolidado")
    public ResponseEntity<ConsolidadoEmpleadoDTO> consolidadoEmpleado(
            @Parameter(description = "ID del empleado", required = true) @PathVariable Long idEmpleado) {
        return ResponseEntity.ok(service.obtenerConsolidadoEmpleado(idEmpleado));
    }

    @Operation(summary = "Consolidado de liquidación", description = "Obtiene consolidado por liquidación")
    @ApiResponses({ @ApiResponse(responseCode = "200", description = "OK"),
            @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
            @ApiResponse(responseCode = "401", description = "No autenticado"),
            @ApiResponse(responseCode = "403", description = "Prohibido"),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor")})
    @GetMapping("/liquidacion/{idLiq}/consolidado")
    public ResponseEntity<Page<ConsolidadoEmpleadoDTO>> consolidadoLiquidacion(
            @Parameter(description = "ID de la liquidación", required = true) @PathVariable Long idLiq,
            @Parameter(description = "Parámetros de paginación") Pageable pageable) {
        return ResponseEntity.ok(service.obtenerConsolidadoLiquidacion(idLiq, pageable));
    }

    @Operation(summary = "Listar por liquidación", description = "Lista detalles por liquidación")
    @ApiResponses({ @ApiResponse(responseCode = "200", description = "OK"),
            @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
            @ApiResponse(responseCode = "401", description = "No autenticado"),
            @ApiResponse(responseCode = "403", description = "Prohibido"),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor")})
    @GetMapping("/liquidacion/{idLiq}")
    public ResponseEntity<Page<LiquidacionAsistenciaDetalleDTO>> listarPorLiquidacion(
            @Parameter(description = "ID de la liquidación", required = true) @PathVariable Long idLiq,
            @Parameter(description = "Parámetros de paginación") Pageable pageable) {
        return ResponseEntity.ok(service.listarPorLiquidacion(idLiq, pageable));
    }

    @Operation(summary = "Buscar por liquidación y empleado", description = "Obtiene detalle por liquidación y empleado")
    @ApiResponses({ @ApiResponse(responseCode = "200", description = "OK"), @ApiResponse(responseCode = "404", description = "No encontrado"),
            @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
            @ApiResponse(responseCode = "401", description = "No autenticado"),
            @ApiResponse(responseCode = "403", description = "Prohibido"),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor")})
    @GetMapping("/liquidacion/{idLiq}/empleado/{idEmpleado}")
    public ResponseEntity<LiquidacionAsistenciaDetalleDTO> buscarPorLiquidacionYEmpleado(
            @Parameter(description = "ID de la liquidación", required = true) @PathVariable Long idLiq,
            @Parameter(description = "ID del empleado", required = true) @PathVariable Long idEmpleado) {
        return ResponseEntity.ok(service.buscarPorLiquidacionYEmpleado(idLiq, idEmpleado));
    }
}