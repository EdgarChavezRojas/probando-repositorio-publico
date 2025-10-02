package org.example.apprrhh.analisisSentimiento.adapters.in;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.apprrhh.analisisSentimiento.application.AnalisisSentimientoService;
import org.example.apprrhh.analisisSentimiento.application.dto.AnalisisSentimientoDTO;
import org.example.apprrhh.analisisSentimiento.application.dto.AnalisisSentimientoRequest;
import org.example.apprrhh.analisisSentimiento.domain.AnalisisSentimiento;
import org.example.apprrhh.analisisSentimiento.infrastructure.AnalisisSentimientoException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/analisis-sentimiento")
@RequiredArgsConstructor
@PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
public class AnalisisSentimientoController {

    private final AnalisisSentimientoService service;

    @Operation(summary = "Crear análisis de sentimiento", description = "Crea un nuevo análisis de sentimiento.",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Análisis creado", content = @Content(schema = @Schema(implementation = AnalisisSentimientoDTO.class))),
        @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "404", description = "No encontrado")
    })
    @PostMapping
    public ResponseEntity<AnalisisSentimientoDTO> crear(@Valid @RequestBody AnalisisSentimientoRequest request) {
        return ResponseEntity.ok(service.crear(request));
    }

    @Operation(summary = "Actualizar análisis de sentimiento", description = "Actualiza un análisis de sentimiento existente.",
           security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Análisis actualizado", content = @Content(schema = @Schema(implementation = AnalisisSentimientoDTO.class))),
        @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "404", description = "No encontrado")
    })
    @PutMapping("/{id}")
    public ResponseEntity<AnalisisSentimientoDTO> actualizar(
            @Parameter(description = "ID del análisis de sentimiento") @PathVariable Long id,
            @Valid @RequestBody AnalisisSentimientoRequest request) {
        return ResponseEntity.ok(service.actualizar(id, request));
    }

    @Operation(summary = "Eliminar análisis de sentimiento", description = "Elimina un análisis de sentimiento por ID.")
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Eliminado correctamente"),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "404", description = "No encontrado")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@Parameter(description = "ID del análisis de sentimiento") @PathVariable Long id) {
        service.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Listar análisis de sentimiento", description = "Lista todos los análisis de sentimiento paginados.",
            security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Listado paginado", content = @Content(schema = @Schema(implementation = AnalisisSentimientoDTO.class))),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido")
    })
    @GetMapping
    public ResponseEntity<Page<AnalisisSentimientoDTO>> listar(Pageable pageable) {
        return ResponseEntity.ok(service.listar(pageable));
    }

    @Operation(summary = "Listar análisis por empleado", description = "Lista análisis de sentimiento por ID de empleado.",
            security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Listado paginado", content = @Content(schema = @Schema(implementation = AnalisisSentimientoDTO.class))),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "404", description = "No encontrado")
    })
    @GetMapping("/empleado/{idEmpleado}")
    public ResponseEntity<Page<AnalisisSentimientoDTO>> listarPorEmpleado(
            @Parameter(description = "ID del empleado") @PathVariable Long idEmpleado, Pageable pageable) {
        return ResponseEntity.ok(service.listarPorEmpleado(idEmpleado, pageable));
    }

    @Operation(summary = "Estadísticas por origen", description = "Obtiene estadísticas agrupadas por origen.",
            security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Estadísticas por origen"),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido")
    })
    @GetMapping("/estadisticas/origen")
    public ResponseEntity<List<Object[]>> estadisticasPorOrigen() {
        return ResponseEntity.ok(service.estadisticasPorOrigen());
    }

    @Operation(summary = "Tendencia diaria", description = "Obtiene la tendencia diaria de los análisis de sentimiento.",
            security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Tendencia diaria"),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido")
    })
    @GetMapping("/estadisticas/tendencia")
    public ResponseEntity<List<Object[]>> tendenciaDiaria() {
        return ResponseEntity.ok(service.tendenciaDiaria());
    }

    @Operation(summary = "Obtener por origen", description = "Obtiene análisis de sentimiento por origen.",
            security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Listado paginado por origen", content = @Content(schema = @Schema(implementation = AnalisisSentimiento.class))),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "404", description = "No encontrado")
    })
    @GetMapping("/origen/{origen}")
    public ResponseEntity<Page<AnalisisSentimiento>> obtenerPorOrigen(
            @Parameter(description = "Origen del análisis") @PathVariable String origen,
            Pageable pageable) {
        return ResponseEntity.ok(service.obtenerPorOrigen(origen, pageable));
    }

    @Operation(summary = "Obtener por rango de fechas", description = "Obtiene análisis de sentimiento entre dos fechas.",
            security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Listado paginado por rango de fechas", content = @Content(schema = @Schema(implementation = AnalisisSentimiento.class))),
        @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido")
    })
    @GetMapping("/rango")
    public ResponseEntity<Page<AnalisisSentimiento>> obtenerPorRangoFechas(
            @Parameter(description = "Fecha desde (ISO 8601)") @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime desde,
            @Parameter(description = "Fecha hasta (ISO 8601)") @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime hasta,
            Pageable pageable) {
        return ResponseEntity.ok(service.obtenerPorRangoFechas(desde, hasta, pageable));
    }
    @GetMapping("/test-error")
    public void testError() {
        throw new AnalisisSentimientoException("Error de prueba");
    }
}