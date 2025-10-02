package org.example.apprrhh.evaluacionDesempeno.adapters.in;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.apprrhh.evaluacionDesempeno.application.EvaluacionDesempenoService;
import org.example.apprrhh.evaluacionDesempeno.application.dto.ConsolidadoEvaluacionDTO;
import org.example.apprrhh.evaluacionDesempeno.application.dto.EvaluacionDesempenoDTO;
import org.example.apprrhh.evaluacionDesempeno.application.dto.EvaluacionDesempenoRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Evaluación de Desempeño", description = "Operaciones relacionadas con la gestión de evaluaciones de desempeño de empleados")
@RestController
@RequestMapping("/api/evaluacion-desempeno")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
public class EvaluacionDesempenoController {

    private final EvaluacionDesempenoService service;

    @Operation(summary = "Crear evaluación", description = "Crea una nueva evaluación de desempeño")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Creado"),
        @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @PostMapping
    public ResponseEntity<EvaluacionDesempenoDTO> crear(@Valid @RequestBody EvaluacionDesempenoRequest request) {
        return ResponseEntity.ok(service.crear(request));
    }

    @Operation(summary = "Actualizar evaluación", description = "Actualiza una evaluación existente")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Actualizado"),
        @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "404", description = "No encontrado"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @PutMapping("/{id}")
    public ResponseEntity<EvaluacionDesempenoDTO> actualizar(@PathVariable Long id,
                                                             @Valid @RequestBody EvaluacionDesempenoRequest request) {
        return ResponseEntity.ok(service.actualizar(id, request));
    }

    @Operation(summary = "Eliminar evaluación", description = "Elimina una evaluación por ID")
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

    @Operation(summary = "Obtener evaluación", description = "Obtiene una evaluación por ID")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "OK"),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "404", description = "No encontrado"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @GetMapping("/{id}")
    public ResponseEntity<EvaluacionDesempenoDTO> obtenerPorId(@PathVariable Long id) {
        service.findById(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Listar evaluaciones", description = "Lista paginada de evaluaciones")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "OK"),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @GetMapping
    public ResponseEntity<Page<EvaluacionDesempenoDTO>> listar(Pageable pageable) {
        return ResponseEntity.ok(service.listar(pageable));
    }

    @Operation(summary = "Listar por empleado", description = "Lista evaluaciones por empleado")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "OK"),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @GetMapping("/empleado/{idEmpleado}")
    public ResponseEntity<Page<EvaluacionDesempenoDTO>> listarPorEmpleado(@PathVariable Long idEmpleado,
                                                                          Pageable pageable) {
        return ResponseEntity.ok(service.listarPorEmpleado(idEmpleado, pageable));
    }

    @Operation(summary = "Listar por periodo", description = "Lista evaluaciones por periodo")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "OK"),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @GetMapping("/periodo/{periodo}")
    public ResponseEntity<Page<EvaluacionDesempenoDTO>> listarPorPeriodo(@PathVariable String periodo,
                                                                         Pageable pageable) {
        return ResponseEntity.ok(service.listarPorPeriodo(periodo, pageable));
    }

    @Operation(summary = "Obtener consolidado", description = "Obtiene el consolidado de evaluaciones")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "OK"),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @GetMapping("/consolidado")
    public ResponseEntity<List<ConsolidadoEvaluacionDTO>> obtenerConsolidado() {
        return ResponseEntity.ok(service.obtenerConsolidado());
    }

    @Operation(summary = "Exportar consolidado PDF", description = "Exporta el consolidado en PDF")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "OK"),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @GetMapping("/consolidado/export/pdf")
    public ResponseEntity<byte[]> exportarConsolidadoPdf() {
        byte[] pdfBytes = service.exportarConsolidadoPdf();
        return ResponseEntity.ok()
                .header("Content-Disposition", "attachment; filename=consolidado_evaluaciones.pdf")
                .header("Content-Type", "application/pdf")
                .body(pdfBytes);
    }
}