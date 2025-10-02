package org.example.apprrhh.recomendacionCurso.adapters.in;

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
import org.example.apprrhh.recomendacionCurso.application.RecomendacionCursoService;
import org.example.apprrhh.recomendacionCurso.application.dto.CursoDuracionDTO;
import org.example.apprrhh.recomendacionCurso.application.dto.RecomendacionCursoDTO;
import org.example.apprrhh.recomendacionCurso.application.dto.RecomendacionCursoRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/recomendaciones")
@RequiredArgsConstructor
@Tag(name = "Recomendaciones", description = "APIs para recomendaciones de cursos")
@SecurityRequirement(name = "bearerAuth")
@PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
public class RecomendacionCursoController {

    private final RecomendacionCursoService service;

    @Operation(summary = "Crear recomendación", description = "Crea una nueva recomendación de curso")
    @ApiResponses({ @ApiResponse(responseCode = "201", description = "Creada"),
            @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
            @ApiResponse(responseCode = "401", description = "No autorizado"),
            @ApiResponse(responseCode = "403", description = "Prohibido"),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor")})
    @PostMapping
    public ResponseEntity<RecomendacionCursoDTO> crear(
            @RequestBody(description = "Datos de la recomendación",
                required = true,
                content = @Content(schema = @Schema(implementation = RecomendacionCursoRequest.class)))
            @org.springframework.web.bind.annotation.RequestBody @Valid RecomendacionCursoRequest request) {
        return ResponseEntity.ok(service.crear(request));
    }

    @Operation(summary = "Recomendar usando IA", description = "Genera una recomendación automática")
    @ApiResponses({ @ApiResponse(responseCode = "200", description = "OK"),
            @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
            @ApiResponse(responseCode = "401", description = "No autorizado"),
            @ApiResponse(responseCode = "403", description = "Prohibido"),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor")})
    @PostMapping("/recomendar")
    public ResponseEntity<RecomendacionCursoDTO> recomendar(
            @RequestBody(description = "Parámetros para recomendación",
                required = true,
                content = @Content(schema = @Schema(implementation = RecomendacionCursoRequest.class)))
            @org.springframework.web.bind.annotation.RequestBody RecomendacionCursoRequest request) {
        RecomendacionCursoDTO dto = service.recomendar(request);
        return ResponseEntity.ok(dto);
    }

    @Operation(summary = "Actualizar recomendación", description = "Actualiza una recomendación existente")
    @ApiResponses({ @ApiResponse(responseCode = "200", description = "Actualizada"),
            @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
            @ApiResponse(responseCode = "401", description = "No autorizado"),
            @ApiResponse(responseCode = "403", description = "Prohibido"),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor")})
    @PutMapping("/{id}")
    public ResponseEntity<RecomendacionCursoDTO> actualizar(
            @Parameter(description = "ID de la recomendación", required = true)
            @PathVariable Long id,
            @RequestBody(description = "Datos de actualización",
                required = true,
                content = @Content(schema = @Schema(implementation = RecomendacionCursoRequest.class)))
            @org.springframework.web.bind.annotation.RequestBody @Valid RecomendacionCursoRequest request
    ) {
        return ResponseEntity.ok(service.actualizar(id, request));
    }

    @Operation(summary = "Eliminar recomendación", description = "Elimina una recomendación por ID")
    @ApiResponses({ @ApiResponse(responseCode = "204", description = "Eliminada"),
            @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
            @ApiResponse(responseCode = "401", description = "No autorizado"),
            @ApiResponse(responseCode = "403", description = "Prohibido"),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor")})
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(
            @Parameter(description = "ID de la recomendación", required = true)
            @PathVariable Long id) {
        service.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Listar recomendaciones", description = "Lista paginada de recomendaciones")
    @ApiResponses({ @ApiResponse(responseCode = "200", description = "OK"),
            @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
            @ApiResponse(responseCode = "401", description = "No autorizado"),
            @ApiResponse(responseCode = "403", description = "Prohibido"),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor")})
    @GetMapping
    public ResponseEntity<Page<RecomendacionCursoDTO>> listar(
            @Parameter(description = "Parámetros de paginación") Pageable pageable) {
        return ResponseEntity.ok(service.listar(pageable));
    }

    @Operation(summary = "Listar por empleado", description = "Lista recomendaciones por empleado")
    @ApiResponses({ @ApiResponse(responseCode = "200", description = "OK"),
            @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
            @ApiResponse(responseCode = "401", description = "No autorizado"),
            @ApiResponse(responseCode = "403", description = "Prohibido"),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor")})
    @GetMapping("/empleado/{idEmpleado}")
    public ResponseEntity<Page<RecomendacionCursoDTO>> listarPorEmpleado(
            @Parameter(description = "ID del empleado", required = true)
            @PathVariable Long idEmpleado, @Parameter(description = "Parámetros de paginación") Pageable pageable) {
        return ResponseEntity.ok(service.listarPorEmpleado(idEmpleado, pageable));
    }

    @Operation(summary = "Listar por curso", description = "Lista recomendaciones por curso")
    @ApiResponses({ @ApiResponse(responseCode = "200", description = "OK"),
            @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
            @ApiResponse(responseCode = "401", description = "No autorizado"),
            @ApiResponse(responseCode = "403", description = "Prohibido"),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor")})
    @GetMapping("/curso/{idCurso}")
    public ResponseEntity<Page<RecomendacionCursoDTO>> listarPorCurso(
            @Parameter(description = "ID del curso", required = true)
            @PathVariable Long idCurso, @Parameter(description = "Parámetros de paginación") Pageable pageable) {
        return ResponseEntity.ok(service.listarPorCurso(idCurso, pageable));
    }

    @Operation(summary = "Listar por modelo", description = "Lista recomendaciones por modelo de IA")
    @ApiResponses({ @ApiResponse(responseCode = "200", description = "OK"),
            @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
            @ApiResponse(responseCode = "401", description = "No autorizado"),
            @ApiResponse(responseCode = "403", description = "Prohibido"),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor")})
    @GetMapping("/modelo/{idModelo}")
    public ResponseEntity<Page<RecomendacionCursoDTO>> listarPorModelo(
            @Parameter(description = "ID del modelo", required = true)
            @PathVariable Long idModelo, @Parameter(description = "Parámetros de paginación") Pageable pageable) {
        return ResponseEntity.ok(service.listarPorModelo(idModelo, pageable));
    }

    @Operation(summary = "Top cursos por duración", description = "Devuelve los cursos más recomendados por duración")
    @ApiResponses({ @ApiResponse(responseCode = "200", description = "OK"),
            @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
            @ApiResponse(responseCode = "401", description = "No autorizado"),
            @ApiResponse(responseCode = "403", description = "Prohibido"),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor")})
    @GetMapping("/top-cursos")
    public ResponseEntity<List<CursoDuracionDTO>> topCursosPorDuracion() {
        return ResponseEntity.ok(service.topCursosPorDuracion());
    }

    @Operation(summary = "Actualizar decisión", description = "Acepta o rechaza una recomendación")
    @ApiResponses({ @ApiResponse(responseCode = "200", description = "OK"),
            @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
            @ApiResponse(responseCode = "401", description = "No autorizado"),
            @ApiResponse(responseCode = "403", description = "Prohibido"),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor")})
    @PatchMapping("/{id}/decision")
    public ResponseEntity<RecomendacionCursoDTO> decision(
            @Parameter(description = "ID de la recomendación", required = true)
            @PathVariable Long id,
            @Parameter(description = "Indica si se acepta la recomendación")
            @RequestParam boolean aceptada) {
        return ResponseEntity.ok(service.actualizarDecision(id, aceptada));
    }

    @Operation(summary = "Filtrar por duración", description = "Filtra recomendaciones por rango de duración")
    @ApiResponses({ @ApiResponse(responseCode = "200", description = "OK"),
            @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
            @ApiResponse(responseCode = "401", description = "No autorizado"),
            @ApiResponse(responseCode = "403", description = "Prohibido"),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor")})
    @GetMapping("/duracion")
    public ResponseEntity<Page<RecomendacionCursoDTO>> porDuracion(
            @Parameter(description = "Duración mínima en horas", example = "1")
            @RequestParam Integer min,
            @Parameter(description = "Duración máxima en horas", example = "8")
            @RequestParam Integer max,
            @Parameter(description = "Parámetros de paginación") Pageable pageable) {
        return ResponseEntity.ok(service.filtrarPorDuracion(min, max, pageable));
    }

    @Operation(summary = "Filtrar por periodo", description = "Filtra recomendaciones por rango de fechas")
    @ApiResponses({ @ApiResponse(responseCode = "200", description = "OK"),
            @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
            @ApiResponse(responseCode = "401", description = "No autorizado"),
            @ApiResponse(responseCode = "403", description = "Prohibido"),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor")})
    @GetMapping("/periodo")
    public ResponseEntity<Page<RecomendacionCursoDTO>> porPeriodo(
            @Parameter(description = "Fecha desde (YYYY-MM-DD)", example = "2024-01-01")
            @RequestParam LocalDate desde,
            @Parameter(description = "Fecha hasta (YYYY-MM-DD)", example = "2024-12-31")
            @RequestParam LocalDate hasta,
            @Parameter(description = "Parámetros de paginación") Pageable pageable) {
        return ResponseEntity.ok(service.filtrarPorPeriodo(desde, hasta, pageable));
    }

    @Operation(summary = "Aceptadas por empleado", description = "Lista recomendaciones aceptadas de un empleado")
    @ApiResponses({ @ApiResponse(responseCode = "200", description = "OK"),
            @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
            @ApiResponse(responseCode = "401", description = "No autorizado"),
            @ApiResponse(responseCode = "403", description = "Prohibido"),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor")})
    @GetMapping("/aceptadas/{idEmpleado}")
    public ResponseEntity<Page<RecomendacionCursoDTO>> aceptadas(
            @Parameter(description = "ID del empleado", required = true)
            @PathVariable Long idEmpleado, @Parameter(description = "Parámetros de paginación") Pageable pageable) {
        return ResponseEntity.ok(service.recomendacionesAceptadas(idEmpleado, pageable));
    }

    @Operation(summary = "Rechazadas", description = "Lista recomendaciones rechazadas")
    @ApiResponses({ @ApiResponse(responseCode = "200", description = "OK"),
            @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
            @ApiResponse(responseCode = "401", description = "No autorizado"),
            @ApiResponse(responseCode = "403", description = "Prohibido"),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor")})
    @GetMapping("/rechazadas")
    public ResponseEntity<Page<RecomendacionCursoDTO>> rechazadas(
            @Parameter(description = "Parámetros de paginación") Pageable pageable) {
        return ResponseEntity.ok(service.recomendacionesRechazadas(pageable));
    }
}