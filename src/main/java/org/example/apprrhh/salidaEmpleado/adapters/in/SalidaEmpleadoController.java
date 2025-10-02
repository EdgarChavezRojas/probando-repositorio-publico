package org.example.apprrhh.salidaEmpleado.adapters.in;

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
import org.example.apprrhh.salidaEmpleado.application.SalidaEmpleadoService;
import org.example.apprrhh.salidaEmpleado.application.dto.ConsolidadoAutorizadorDTO;
import org.example.apprrhh.salidaEmpleado.application.dto.SalidaEmpleadoDTO;
import org.example.apprrhh.salidaEmpleado.application.dto.SalidaEmpleadoRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/salida-empleado")
@RequiredArgsConstructor
@Tag(name = "SalidaEmpleado", description = "Gestión de salidas de empleados")
@SecurityRequirement(name = "bearerAuth")
@PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
public class SalidaEmpleadoController {

    private final SalidaEmpleadoService service;

    @Operation(summary = "Crear salida", description = "Registra una nueva salida de empleado")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Creada"),
        @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
            @ApiResponse(responseCode = "401", description = "No autorizado"),
            @ApiResponse(responseCode = "403", description = "Prohibido"),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @PostMapping
    public ResponseEntity<SalidaEmpleadoDTO> crear(
            @RequestBody(description = "Datos de la salida a crear",
                required = true,
                content = @Content(schema = @Schema(implementation = SalidaEmpleadoRequest.class)))
            @org.springframework.web.bind.annotation.RequestBody @Valid SalidaEmpleadoRequest request) {
        return ResponseEntity.ok(service.crear(request));
    }

    @Operation(summary = "Actualizar salida", description = "Actualiza una salida existente")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Actualizada"),
        @ApiResponse(responseCode = "404", description = "No encontrada"),
            @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
            @ApiResponse(responseCode = "401", description = "No autorizado"),
            @ApiResponse(responseCode = "403", description = "Prohibido"),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @PutMapping("/{id}")
    public ResponseEntity<SalidaEmpleadoDTO> actualizar(
            @Parameter(description = "ID de la salida a actualizar", required = true)
            @PathVariable Long id,
            @RequestBody(description = "Datos de la salida a actualizar",
                required = true,
                content = @Content(schema = @Schema(implementation = SalidaEmpleadoRequest.class)))
            @org.springframework.web.bind.annotation.RequestBody @Valid SalidaEmpleadoRequest request) {
        return ResponseEntity.ok(service.actualizar(id, request));
    }

    @Operation(summary = "Listar salidas", description = "Lista paginada de salidas")
    @ApiResponses({ @ApiResponse(responseCode = "200", description = "OK"),
            @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
            @ApiResponse(responseCode = "401", description = "No autorizado"),
            @ApiResponse(responseCode = "403", description = "Prohibido"),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor")})
    @GetMapping
    public ResponseEntity<Page<SalidaEmpleadoDTO>> listar(
            @Parameter(description = "Parámetros de paginación") Pageable pageable) {
        return ResponseEntity.ok(service.listar(pageable));
    }

    @Operation(summary = "Listar por empleado", description = "Lista salidas por ID de empleado")
    @ApiResponses({ @ApiResponse(responseCode = "200", description = "OK"),
            @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
            @ApiResponse(responseCode = "401", description = "No autorizado"),
            @ApiResponse(responseCode = "403", description = "Prohibido"),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor")})
    @GetMapping("/empleado/{idEmpleado}")
    public ResponseEntity<Page<SalidaEmpleadoDTO>> buscarPorEmpleado(
            @Parameter(description = "ID de empleado", required = true)
            @PathVariable Long idEmpleado,
            @Parameter(description = "Parámetros de paginación") Pageable pageable) {
        return ResponseEntity.ok(service.buscarPorEmpleado(idEmpleado, pageable));
    }

    @Operation(summary = "Listar por periodo", description = "Lista salidas en un periodo de fechas")
    @ApiResponses({ @ApiResponse(responseCode = "200", description = "OK"),
            @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
            @ApiResponse(responseCode = "401", description = "No autorizado"),
            @ApiResponse(responseCode = "403", description = "Prohibido"),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor")})
    @GetMapping("/periodo")
    public ResponseEntity<Page<SalidaEmpleadoDTO>> buscarPorPeriodo(
            @Parameter(description = "Fecha desde (YYYY-MM-DD)", required = true, example = "2024-01-01")
            @RequestParam LocalDate desde,
            @Parameter(description = "Fecha hasta (YYYY-MM-DD)", required = true, example = "2024-12-31")
            @RequestParam LocalDate hasta,
            @Parameter(description = "Parámetros de paginación") Pageable pageable) {
        return ResponseEntity.ok(service.buscarPorPeriodo(desde, hasta, pageable));
    }

    @Operation(summary = "Listar por autorizador", description = "Lista salidas por ID de autorizador")
    @ApiResponses({ @ApiResponse(responseCode = "200", description = "OK"),
            @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
            @ApiResponse(responseCode = "401", description = "No autorizado"),
            @ApiResponse(responseCode = "403", description = "Prohibido"),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor")})
    @GetMapping("/autorizador/{idUsuario}")
    public ResponseEntity<Page<SalidaEmpleadoDTO>> buscarPorAutorizador(
            @Parameter(description = "ID del usuario autorizador", required = true)
            @PathVariable Long idUsuario,
            @Parameter(description = "Parámetros de paginación") Pageable pageable) {
        return ResponseEntity.ok(service.buscarPorAutorizador(idUsuario, pageable));
    }

    @Operation(summary = "Auditoría avanzada", description = "Filtra salidas con múltiples criterios")
    @ApiResponses({ @ApiResponse(responseCode = "200", description = "OK"),
            @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
            @ApiResponse(responseCode = "401", description = "No autorizado"),
            @ApiResponse(responseCode = "403", description = "Prohibido"),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor")})
    @GetMapping("/auditoria")
    public ResponseEntity<Page<SalidaEmpleadoDTO>> auditoriaAvanzada(
            @Parameter(description = "ID del empleado")
            @RequestParam(required = false) Long idEmpleado,
            @Parameter(description = "Fecha desde (YYYY-MM-DD)")
            @RequestParam(required = false) LocalDate desde,
            @Parameter(description = "Fecha hasta (YYYY-MM-DD)")
            @RequestParam(required = false) LocalDate hasta,
            @Parameter(description = "ID del tipo de salida")
            @RequestParam(required = false) Long idTipoSalida,
            @Parameter(description = "ID del autorizador")
            @RequestParam(required = false) Long autorizadoPor,
            @Parameter(description = "Parámetros de paginación") Pageable pageable) {
        return ResponseEntity.ok(service.auditoriaAvanzada(idEmpleado, desde, hasta, idTipoSalida, autorizadoPor, pageable));
    }

    @Operation(summary = "Consolidado por autorizador", description = "Consolida salidas por autorizador en un rango de fechas")
    @ApiResponses({ @ApiResponse(responseCode = "200", description = "OK"),
            @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
            @ApiResponse(responseCode = "401", description = "No autorizado"),
            @ApiResponse(responseCode = "403", description = "Prohibido"),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor")})
    @GetMapping("/consolidado/autorizador")
    public ResponseEntity<List<ConsolidadoAutorizadorDTO>> consolidadoAutorizador(
            @Parameter(description = "Fecha desde (YYYY-MM-DD)", required = true)
            @RequestParam LocalDate desde,
            @Parameter(description = "Fecha hasta (YYYY-MM-DD)", required = true)
            @RequestParam LocalDate hasta) {
        return ResponseEntity.ok(service.consolidadoPorAutorizador(desde, hasta));
    }

    @Operation(summary = "Total de salidas por empleado", description = "Cuenta salidas de un empleado en un periodo")
    @ApiResponses({ @ApiResponse(responseCode = "200", description = "OK"),
            @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
            @ApiResponse(responseCode = "401", description = "No autorizado"),
            @ApiResponse(responseCode = "403", description = "Prohibido"),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor")})
    @GetMapping("/consolidado/empleado/{idEmpleado}")
    public ResponseEntity<Long> totalSalidasEmpleado(
            @Parameter(description = "ID del empleado", required = true)
            @PathVariable Long idEmpleado,
            @Parameter(description = "Fecha desde (YYYY-MM-DD)", required = true)
            @RequestParam LocalDate desde,
            @Parameter(description = "Fecha hasta (YYYY-MM-DD)", required = true)
            @RequestParam LocalDate hasta) {
        return ResponseEntity.ok(service.contarSalidasEmpleado(idEmpleado, desde, hasta));
    }

    @Operation(summary = "Eliminar salida", description = "Elimina una salida por ID")
    @ApiResponses({ @ApiResponse(responseCode = "204", description = "Eliminada"),
            @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
            @ApiResponse(responseCode = "401", description = "No autorizado"),
            @ApiResponse(responseCode = "403", description = "Prohibido"),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor")})
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(
            @Parameter(description = "ID de la salida a eliminar", required = true)
            @PathVariable Long id) {
        service.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}