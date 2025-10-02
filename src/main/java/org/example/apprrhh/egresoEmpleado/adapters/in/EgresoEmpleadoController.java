package org.example.apprrhh.egresoEmpleado.adapters.in;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import lombok.RequiredArgsConstructor;
import org.example.apprrhh.egresoEmpleado.application.EgresoEmpleadoService;
import org.example.apprrhh.egresoEmpleado.application.dto.ConsolidadoEgresoDTO;
import org.example.apprrhh.egresoEmpleado.application.dto.EgresoEmpleadoDTO;
import org.example.apprrhh.egresoEmpleado.application.dto.EgresoEmpleadoRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/egreso-empleado")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
public class EgresoEmpleadoController {

    private final EgresoEmpleadoService service;

    @Operation(summary = "Crear egreso de empleado", description = "Crea un nuevo egreso para un empleado.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Egreso creado correctamente"),
        @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
        @ApiResponse(responseCode = "401", description = "No autorizado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @PostMapping
    public ResponseEntity<EgresoEmpleadoDTO> crear(@RequestBody EgresoEmpleadoRequest request) {
        return ResponseEntity.ok(service.crear(request));
    }

    @Operation(summary = "Actualizar egreso de empleado", description = "Actualiza los datos de un egreso de empleado.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Egreso actualizado correctamente"),
        @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
        @ApiResponse(responseCode = "401", description = "No autorizado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "404", description = "Egreso no encontrado"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @PutMapping("/{id}")
    public ResponseEntity<EgresoEmpleadoDTO> actualizar(@PathVariable Long id,
                                                        @RequestBody EgresoEmpleadoRequest request) {
        return ResponseEntity.ok(service.actualizar(id, request));
    }

    @Operation(summary = "Obtener egreso por ID", description = "Devuelve los datos de un egreso de empleado por su ID.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Egreso encontrado"),
        @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
        @ApiResponse(responseCode = "401", description = "No autorizado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "404", description = "Egreso no encontrado"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @GetMapping("/{id}")
    public ResponseEntity<EgresoEmpleadoDTO> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(service.obtenerPorId(id));
    }

    @Operation(summary = "Eliminar egreso de empleado", description = "Elimina un egreso de empleado por su ID.")
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Egreso eliminado"),
        @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
        @ApiResponse(responseCode = "401", description = "No autorizado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "404", description = "Egreso no encontrado"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        service.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Listar egresos de empleados", description = "Devuelve una lista paginada de egresos de empleados.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Lista de egresos"),
        @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
        @ApiResponse(responseCode = "401", description = "No autorizado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @GetMapping
    public ResponseEntity<Page<EgresoEmpleadoDTO>> listar(Pageable pageable) {
        return ResponseEntity.ok(service.listar(pageable));
    }

    @Operation(summary = "Filtrar egresos por empleado", description = "Devuelve una lista paginada de egresos filtrados por empleado.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Lista de egresos filtrados"),
        @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
        @ApiResponse(responseCode = "401", description = "No autorizado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @GetMapping("/filtro/empleado/{idEmpleado}")
    public ResponseEntity<Page<EgresoEmpleadoDTO>> filtrarPorEmpleado(@PathVariable Long idEmpleado, Pageable pageable) {
        return ResponseEntity.ok(service.filtrarPorEmpleado(idEmpleado, pageable));
    }

    @Operation(summary = "Filtrar egresos por periodo", description = "Devuelve una lista paginada de egresos filtrados por periodo.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Lista de egresos filtrados"),
        @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
        @ApiResponse(responseCode = "401", description = "No autorizado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @GetMapping("/filtro/periodo")
    public ResponseEntity<Page<EgresoEmpleadoDTO>> filtrarPorPeriodo(@RequestParam String periodo, Pageable pageable) {
        return ResponseEntity.ok(service.filtrarPorPeriodo(periodo, pageable));
    }

    @Operation(summary = "Filtrar egresos por estado", description = "Devuelve una lista paginada de egresos filtrados por estado.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Lista de egresos filtrados"),
        @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
        @ApiResponse(responseCode = "401", description = "No autorizado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @GetMapping("/filtro/estado")
    public ResponseEntity<Page<EgresoEmpleadoDTO>> filtrarPorEstado(@RequestParam String estado, Pageable pageable) {
        return ResponseEntity.ok(service.filtrarPorEstado(estado, pageable));
    }

    @Operation(summary = "Consolidado de egresos por periodo", description = "Devuelve el consolidado de egresos para un periodo específico.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Consolidado generado"),
        @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
        @ApiResponse(responseCode = "401", description = "No autorizado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "404", description = "Periodo no encontrado"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @GetMapping("/consolidado/{periodo}")
    public ResponseEntity<List<ConsolidadoEgresoDTO>> consolidado(@PathVariable String periodo) {
        return ResponseEntity.ok(service.obtenerConsolidadoPorPeriodo(periodo));
    }

    @Operation(summary = "Aplicar egreso en boleta", description = "Aplica un egreso en una boleta de pago.")
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Egreso aplicado"),
        @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
        @ApiResponse(responseCode = "401", description = "No autorizado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "404", description = "Egreso o boleta no encontrado"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @PostMapping("/{idEgreso}/aplicar/{idBoleta}")
    public ResponseEntity<Void> aplicar(@PathVariable Long idEgreso, @PathVariable Long idBoleta) {
        service.aplicarEgresoEnBoleta(idEgreso, idBoleta);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Generar reporte PDF de egresos", description = "Genera y descarga el reporte PDF de egresos para un periodo.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Reporte generado"),
        @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
        @ApiResponse(responseCode = "401", description = "No autorizado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "404", description = "Periodo no encontrado"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @GetMapping("/reporte/{periodo}")
    public ResponseEntity<byte[]> reporte(@PathVariable String periodo) {
        byte[] pdf = service.generarReportePDF(periodo);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=reporte-egresos.pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdf);
    }
}