package org.example.apprrhh.marcacion.adapters.in;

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
import org.example.apprrhh.marcacion.application.MarcacionService;
import org.example.apprrhh.marcacion.application.dto.EvaluarAsistenciaMarcacionRequest;
import org.example.apprrhh.marcacion.application.dto.EvaluarAsistenciaMarcacionResponse;
import org.example.apprrhh.marcacion.application.dto.MarcacionDTO;
import org.example.apprrhh.marcacion.application.dto.MarcacionRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/marcaciones")
@RequiredArgsConstructor
@Tag(name = "Marcaciones", description = "Gestión de marcaciones de asistencia")
@SecurityRequirement(name = "bearerAuth")
@PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
public class MarcacionController {

    private final MarcacionService service;

    @Operation(summary = "Crear marcación", description = "Registra una nueva marcación")
    @ApiResponses({ @ApiResponse(responseCode = "201", description = "Creada"), @ApiResponse(responseCode = "400", description = "Solicitud inválida"), @ApiResponse(responseCode = "500", description = "Error interno del servidor") })
    @PostMapping
    public ResponseEntity<MarcacionDTO> create(
            @RequestBody(description = "Datos de la marcación",
                required = true,
                content = @Content(schema = @Schema(implementation = MarcacionRequest.class)))
            @org.springframework.web.bind.annotation.RequestBody @Valid MarcacionRequest request) {
        return ResponseEntity.ok(service.create(request));
    }

    @Operation(summary = "Actualizar marcación", description = "Actualiza una marcación existente")
    @ApiResponses({ @ApiResponse(responseCode = "200", description = "Actualizada"), @ApiResponse(responseCode = "404", description = "No encontrada"),
            @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
            @ApiResponse(responseCode = "401", description = "No autorizado"),
            @ApiResponse(responseCode = "403", description = "Prohibido"),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor")})
    @PutMapping("/{id}")
    public ResponseEntity<MarcacionDTO> update(
            @Parameter(description = "ID de la marcación", required = true) @PathVariable Long id,
            @RequestBody(description = "Datos de la marcación",
                required = true,
                content = @Content(schema = @Schema(implementation = MarcacionRequest.class)))
            @org.springframework.web.bind.annotation.RequestBody @Valid MarcacionRequest request) {
        return ResponseEntity.ok(service.update(id, request));
    }

    @Operation(summary = "Eliminar marcación", description = "Elimina una marcación por ID")
    @ApiResponses({ @ApiResponse(responseCode = "204", description = "Eliminada"),
            @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
            @ApiResponse(responseCode = "401", description = "No autorizado"),
            @ApiResponse(responseCode = "403", description = "Prohibido"),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor")})
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @Parameter(description = "ID de la marcación", required = true) @PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Obtener marcación", description = "Obtiene una marcación por ID")
    @ApiResponses({ @ApiResponse(responseCode = "200", description = "OK"), @ApiResponse(responseCode = "404", description = "No encontrada"),
            @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
            @ApiResponse(responseCode = "401", description = "No autorizado"),
            @ApiResponse(responseCode = "403", description = "Prohibido"),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor")})
    @GetMapping("/{id}")
    public ResponseEntity<MarcacionDTO> findById(
            @Parameter(description = "ID de la marcación", required = true) @PathVariable Long id) {
        return ResponseEntity.ok(service.findById(id));
    }

    @Operation(summary = "Listar marcaciones", description = "Lista paginada de marcaciones")
    @ApiResponses({ @ApiResponse(responseCode = "200", description = "OK"),
            @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
            @ApiResponse(responseCode = "401", description = "No autorizado"),
            @ApiResponse(responseCode = "403", description = "Prohibido"),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor")})
    @GetMapping
    public ResponseEntity<Page<MarcacionDTO>> findAll(
            @Parameter(description = "Parámetros de paginación") Pageable pageable) {
        return ResponseEntity.ok(service.findAll(pageable));
    }

    @Operation(summary = "Buscar por empleado y fecha", description = "Lista marcaciones de un empleado en una fecha")
    @ApiResponses({ @ApiResponse(responseCode = "200", description = "OK"),
            @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
            @ApiResponse(responseCode = "401", description = "No autorizado"),
            @ApiResponse(responseCode = "403", description = "Prohibido"),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor")})
    @GetMapping("/empleado/{idEmpleado}/fecha/{fecha}")
    public ResponseEntity<List<MarcacionDTO>> findByEmpleadoAndFecha(
            @Parameter(description = "ID del empleado", required = true) @PathVariable Long idEmpleado,
            @Parameter(description = "Fecha (YYYY-MM-DD)", required = true, example = "2025-01-15")
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha) {
        return ResponseEntity.ok(service.findByEmpleadoAndFecha(idEmpleado, fecha));
    }

    @Operation(summary = "Buscar por rango", description = "Lista marcaciones de un empleado en un rango de fechas")
    @ApiResponses({ @ApiResponse(responseCode = "200", description = "OK"),
            @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
            @ApiResponse(responseCode = "401", description = "No autorizado"),
            @ApiResponse(responseCode = "403", description = "Prohibido"),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor")})
    @GetMapping("/empleado/{idEmpleado}/rango")
    public ResponseEntity<Page<MarcacionDTO>> findByEmpleadoAndRango(
            @Parameter(description = "ID del empleado", required = true) @PathVariable Long idEmpleado,
            @Parameter(description = "Desde (YYYY-MM-DD)", required = true, example = "2025-01-01")
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @Parameter(description = "Hasta (YYYY-MM-DD)", required = true, example = "2025-01-31")
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta,
            @Parameter(description = "Parámetros de paginación") Pageable pageable) {
        return ResponseEntity.ok(service.findByEmpleadoAndRango(idEmpleado, desde, hasta, pageable));
    }

    @Operation(summary = "Calcular horas trabajadas", description = "Calcula horas trabajadas de un empleado en una fecha")
    @ApiResponses({ @ApiResponse(responseCode = "200", description = "OK"),
            @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
            @ApiResponse(responseCode = "401", description = "No autorizado"),
            @ApiResponse(responseCode = "403", description = "Prohibido"),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor")})
    @GetMapping("/empleado/{idEmpleado}/fecha/{fecha}/horas")
    public ResponseEntity<Long> calcularHorasTrabajadas(
            @Parameter(description = "ID del empleado", required = true) @PathVariable Long idEmpleado,
            @Parameter(description = "Fecha (YYYY-MM-DD)", required = true, example = "2025-01-15")
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha) {
        return ResponseEntity.ok(service.calcularHorasTrabajadas(idEmpleado, fecha));
    }

    @Operation(summary = "Evaluar asistencia", description = "Evalúa asistencia de un empleado en una fecha")
    @ApiResponses({ @ApiResponse(responseCode = "200", description = "OK"), @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
            @ApiResponse(responseCode = "401", description = "No autorizado"),
            @ApiResponse(responseCode = "403", description = "Prohibido"),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor")})
    @PostMapping("/evaluar-asistencia")
    public ResponseEntity<EvaluarAsistenciaMarcacionResponse> evaluarAsistenciaMarcacion(
            @RequestBody(description = "Parámetros de evaluación",
                required = true,
                content = @Content(schema = @Schema(implementation = EvaluarAsistenciaMarcacionRequest.class)))
            @org.springframework.web.bind.annotation.RequestBody @Valid EvaluarAsistenciaMarcacionRequest request) {
        var resultado = service.evaluarAsistenciaPorEmpleadoYFecha(request);
        return ResponseEntity.ok(new EvaluarAsistenciaMarcacionResponse(resultado));
    }
}