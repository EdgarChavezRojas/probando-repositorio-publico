package org.example.apprrhh.okr.adapters.in;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.example.apprrhh.okr.application.OKRService;
import org.example.apprrhh.okr.application.dto.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/okr")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "OKR", description = "Operaciones relacionadas con la gestión de OKR (Objectives and Key Results)")
@PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
public class OKRController {

    private final OKRService service;

    @Operation(summary = "Crear OKR", description = "Crea un OKR")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "OK"),
        @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @PostMapping
    public ResponseEntity<OKRDTO> crear(@RequestBody OKRRequest request) {
        return ResponseEntity.ok(service.crear(request));
    }

    @Operation(summary = "Obtener OKR", description = "Obtiene un OKR por ID")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "OK"),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "404", description = "No encontrado"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @GetMapping("/{id}")
    public ResponseEntity<OKRDTO> obtener(@PathVariable Long id) {
        return ResponseEntity.ok(service.obtener(id));
    }

    @Operation(summary = "Listar por evaluación", description = "Lista OKR por idEvaluación")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "OK"),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @GetMapping("/evaluacion/{idEvaluacion}")
    public ResponseEntity<Page<OKRDTO>> listarPorEvaluacion(@PathVariable Long idEvaluacion, Pageable pageable) {
        return ResponseEntity.ok(service.listarPorEvaluacion(idEvaluacion, pageable));
    }

    @Operation(summary = "Actualizar OKR", description = "Actualiza un OKR")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Actualizado"),
        @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "404", description = "No encontrado"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @PutMapping("/{id}")
    public ResponseEntity<OKRDTO> actualizar(@PathVariable Long id, @RequestBody OKRRequest request) {
        return ResponseEntity.ok(service.actualizar(id, request));
    }

    @Operation(summary = "Eliminar OKR", description = "Elimina un OKR por ID")
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Eliminado"),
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

    @Operation(summary = "Cumplimiento promedio", description = "Devuelve cumplimiento promedio por evaluación")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "OK"),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "404", description = "No encontrado"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @GetMapping("/analitica/cumplimiento/evaluacion/{idEvaluacion}")
    public ResponseEntity<OKRCumplimientoDTO> cumplimientoPromedio(@PathVariable Long idEvaluacion) {
        return ResponseEntity.ok(service.cumplimientoPromedioPorEvaluacion(idEvaluacion));
    }

    @Operation(summary = "Ranking", description = "Ranking de OKR por periodo")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "OK"),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @GetMapping("/analitica/ranking")
    public ResponseEntity<Page<OKRRankingDTO>> rankingPorPeriodo(
            @RequestParam String periodo,
            Pageable pageable) {
        return ResponseEntity.ok(service.rankingPorPeriodo(periodo, pageable));
    }

    @Operation(summary = "Listar OKR", description = "Lista paginada de OKR")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "OK"),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @GetMapping
    public ResponseEntity<Page<OKRDTO>> obtenerTodos(Pageable pageable) {
        return ResponseEntity.ok(service.findAll(pageable));
    }

    @Operation(summary = "Dashboard resumen", description = "Resumen de dashboard entre fechas")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "OK"),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @GetMapping("/dashboard/resumen")
    public ResponseEntity<Page<OKRDashboardResumenDTO>> dashboardResumen(
            @RequestParam String desde,
            @RequestParam String hasta,
            Pageable pageable) {
        return ResponseEntity.ok(service.resumenDashboard(desde, hasta, pageable));
    }
}