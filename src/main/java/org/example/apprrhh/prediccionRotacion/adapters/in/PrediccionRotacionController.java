package org.example.apprrhh.prediccionRotacion.adapters.in;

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
import org.example.apprrhh.prediccionRotacion.application.PrediccionRotacionService;
import org.example.apprrhh.prediccionRotacion.application.dto.PrediccionRotacionDTO;
import org.example.apprrhh.prediccionRotacion.application.dto.PrediccionRotacionRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/prediccion-rotacion")
@RequiredArgsConstructor
@Tag(name = "PrediccionRotacion", description = "Predicciones de rotación de personal")
@SecurityRequirement(name = "bearerAuth")
@PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
public class PrediccionRotacionController {

    private final PrediccionRotacionService service;

    @Operation(summary = "Crear predicción", description = "Crea una nueva predicción de rotación")
    @ApiResponses({ @ApiResponse(responseCode = "201", description = "Creada") })
    @PostMapping
    public ResponseEntity<PrediccionRotacionDTO> crear(
            @RequestBody(description = "Datos de la predicción",
                required = true,
                content = @Content(schema = @Schema(implementation = PrediccionRotacionRequest.class)))
            @org.springframework.web.bind.annotation.RequestBody @Valid PrediccionRotacionRequest request) {
        return ResponseEntity.ok(service.crear(request));
    }

    @Operation(summary = "Listar por empleado", description = "Lista predicciones por empleado")
    @ApiResponses({ @ApiResponse(responseCode = "200", description = "OK") })
    @GetMapping("/empleado/{idEmpleado}")
    public ResponseEntity<Page<PrediccionRotacionDTO>> listarPorEmpleado(
            @Parameter(description = "ID del empleado", required = true)
            @PathVariable Long idEmpleado, @Parameter(description = "Parámetros de paginación") Pageable pageable) {
        return ResponseEntity.ok(service.listarPorEmpleado(idEmpleado, pageable));
    }

    @Operation(summary = "Listar por modelo", description = "Lista predicciones por modelo")
    @ApiResponses({ @ApiResponse(responseCode = "200", description = "OK") })
    @GetMapping("/modelo/{idModelo}")
    public ResponseEntity<Page<PrediccionRotacionDTO>> listarPorModelo(
            @Parameter(description = "ID del modelo", required = true)
            @PathVariable Long idModelo, @Parameter(description = "Parámetros de paginación") Pageable pageable) {
        return ResponseEntity.ok(service.listarPorModelo(idModelo, pageable));
    }

    @Operation(summary = "Promedio por modelo", description = "Obtiene el promedio de riesgo por modelo")
    @ApiResponses({ @ApiResponse(responseCode = "200", description = "OK") })
    @GetMapping("/modelo/{idModelo}/promedio")
    public ResponseEntity<Double> promedioPorModelo(
            @Parameter(description = "ID del modelo", required = true)
            @PathVariable Long idModelo) {
        return ResponseEntity.ok(service.promedioPorModelo(idModelo));
    }

    @Operation(summary = "Consolidado de riesgo", description = "Retorna consolidado de riesgo por empleado")
    @ApiResponses({ @ApiResponse(responseCode = "200", description = "OK") })
    @GetMapping("/consolidado")
    public ResponseEntity<List<Map<String, Object>>> consolidadoRiesgoPorEmpleado() {
        return ResponseEntity.ok(service.consolidadoRiesgoPorEmpleado());
    }

    @Operation(summary = "Listar por rango de fechas", description = "Lista predicciones por rango de fechas para un empleado")
    @ApiResponses({ @ApiResponse(responseCode = "200", description = "OK") })
    @GetMapping("/empleado/{idEmpleado}/rango-fechas")
    public ResponseEntity<Page<PrediccionRotacionDTO>> listarPorRangoFechas(
            @Parameter(description = "ID del empleado", required = true)
            @PathVariable Long idEmpleado,
            @Parameter(description = "Fecha y hora desde (YYYY-MM-DDThh:mm:ss)", example = "2024-01-01T00:00:00")
            @RequestParam String desde,
            @Parameter(description = "Fecha y hora hasta (YYYY-MM-DDThh:mm:ss)", example = "2024-12-31T23:59:59")
            @RequestParam String hasta,
            @Parameter(description = "Parámetros de paginación") Pageable pageable) {
        LocalDateTime desdeDateTime = LocalDateTime.parse(desde);
        LocalDateTime hastaDateTime = LocalDateTime.parse(hasta);
        return ResponseEntity.ok(service.buscarPorRangoFechas(idEmpleado, desdeDateTime, hastaDateTime, pageable));
    }

    @Operation(summary = "Empleados en riesgo", description = "Lista empleados en riesgo de rotación sobre un umbral")
    @ApiResponses({ @ApiResponse(responseCode = "200", description = "OK") })
    @GetMapping("/riesgo")
    public ResponseEntity<Page<PrediccionRotacionDTO>> empleadosEnRiesgo(
            @Parameter(description = "Umbral de riesgo", example = "0.8")
            @RequestParam(defaultValue = "0.8") Double umbral,
            @Parameter(description = "Parámetros de paginación") Pageable pageable) {
        return ResponseEntity.ok(service.empleadosEnRiesgo(umbral, pageable));
    }

    @Operation(summary = "Distribución por modelo", description = "Distribución de predicciones por modelo")
    @ApiResponses({ @ApiResponse(responseCode = "200", description = "OK") })
    @GetMapping("/distribucion-modelo")
    public ResponseEntity<List<Map<String, Object>>> distribucionPorModelo() {
        return ResponseEntity.ok(service.distribucionPorModelo());
    }

    @Operation(summary = "Explicabilidad de predicción", description = "Obtiene la explicabilidad de una predicción")
    @ApiResponses({ @ApiResponse(responseCode = "200", description = "OK"), @ApiResponse(responseCode = "404", description = "No encontrada") })
    @GetMapping("/{idPred}/explicabilidad")
    public ResponseEntity<Map<String, Double>> obtenerExplicabilidad(
            @Parameter(description = "ID de la predicción", required = true)
            @PathVariable Long idPred) {
        return ResponseEntity.ok(service.obtenerExplicabilidad(idPred));
    }

    @Operation(summary = "Actualizar predicción", description = "Actualiza una predicción existente")
    @ApiResponses({ @ApiResponse(responseCode = "200", description = "Actualizada") })
    @PutMapping("/{id}")
    public ResponseEntity<PrediccionRotacionDTO> actualizar(
            @Parameter(description = "ID de la predicción a actualizar", required = true)
            @PathVariable Long id,
            @RequestBody(description = "Cuerpo de la predicción",
                required = true,
                content = @Content(schema = @Schema(implementation = PrediccionRotacionRequest.class)))
            @org.springframework.web.bind.annotation.RequestBody @Valid PrediccionRotacionRequest request
    ) {
        return ResponseEntity.ok(service.actualizar(id, request));
    }

    @Operation(summary = "Eliminar predicción", description = "Elimina una predicción por ID")
    @ApiResponses({ @ApiResponse(responseCode = "204", description = "Eliminada") })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(
            @Parameter(description = "ID de la predicción a eliminar", required = true)
            @PathVariable Long id) {
        service.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}