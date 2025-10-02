package org.example.apprrhh.capacitacion.adapters.in;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.example.apprrhh.capacitacion.application.CapacitacionService;
import org.example.apprrhh.capacitacion.application.dto.CapacitacionDTO;
import org.example.apprrhh.capacitacion.application.dto.CapacitacionRequest;
import org.example.apprrhh.capacitacion.application.dto.ConsolidadoCapacitacionDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@Tag(name = "Capacitación", description = "Operaciones relacionadas con la gestión de capacitaciones de empleados")
@RestController
@RequestMapping("/api/capacitacion")
@RequiredArgsConstructor
@PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
public class CapacitacionController {

    private final CapacitacionService service;

    @Operation(summary = "Crear capacitación", description = "Crea una nueva capacitación.", security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Capacitación creada", content = @Content(schema = @Schema(implementation = CapacitacionDTO.class))),
        @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @PostMapping
    public CapacitacionDTO crear(@RequestBody CapacitacionRequest request) {
        return service.crear(request);
    }

    @Operation(summary = "Actualizar capacitación", description = "Actualiza una capacitación existente.", security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Capacitación actualizada", content = @Content(schema = @Schema(implementation = CapacitacionDTO.class))),
        @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "404", description = "No encontrado"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @PutMapping("/{id}")
    public CapacitacionDTO actualizar(@PathVariable Long id, @RequestBody CapacitacionRequest request) {
        return service.actualizar(id, request);
    }

    @Operation(summary = "Eliminar capacitación", description = "Elimina una capacitación por su ID.", security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Eliminado correctamente"),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "404", description = "No encontrado"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @DeleteMapping("/{id}")
    public void eliminar(@PathVariable Long id) {
        service.eliminar(id);
    }

    @Operation(summary = "Listar capacitaciones", description = "Lista todas las capacitaciones paginadas.", security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Listado paginado", content = @Content(schema = @Schema(implementation = CapacitacionDTO.class))),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @GetMapping
    public Page<CapacitacionDTO> listar(Pageable pageable) {
        return service.listar(pageable);
    }

    @Operation(summary = "Listar capacitaciones por empleado", description = "Lista capacitaciones por ID de empleado.", security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Listado paginado", content = @Content(schema = @Schema(implementation = CapacitacionDTO.class))),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "404", description = "No encontrado"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @GetMapping("/empleado/{idEmpleado}")
    public Page<CapacitacionDTO> listarPorEmpleado(@PathVariable Long idEmpleado, Pageable pageable) {
        return service.listarPorEmpleado(idEmpleado, pageable);
    }

    @Operation(summary = "Listar capacitaciones por curso", description = "Lista capacitaciones por ID de curso.", security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Listado paginado", content = @Content(schema = @Schema(implementation = CapacitacionDTO.class))),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "404", description = "No encontrado"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @GetMapping("/curso/{idCurso}")
    public Page<CapacitacionDTO> listarPorCurso(@PathVariable Long idCurso, Pageable pageable) {
        return service.listarPorCurso(idCurso, pageable);
    }

    @Operation(summary = "Listar capacitaciones por fecha", description = "Lista capacitaciones entre dos fechas.", security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Listado paginado", content = @Content(schema = @Schema(implementation = CapacitacionDTO.class))),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @GetMapping("/fecha")
    public Page<CapacitacionDTO> listarPorFecha(@RequestParam LocalDate desde,
                                                @RequestParam LocalDate hasta,
                                                Pageable pageable) {
        return service.listarPorFecha(desde, hasta, pageable);
    }

    @Operation(summary = "Obtener consolidado de capacitaciones", description = "Obtiene el consolidado de capacitaciones.", security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Consolidado obtenido", content = @Content(schema = @Schema(implementation = ConsolidadoCapacitacionDTO.class))),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @GetMapping("/consolidado")
    public ResponseEntity<List<ConsolidadoCapacitacionDTO>> obtenerConsolidado() {
        return ResponseEntity.ok(service.obtenerConsolidado());
    }

    @Operation(summary = "Filtrar capacitaciones", description = "Filtra capacitaciones por curso, fechas y certificado.", security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Listado paginado", content = @Content(schema = @Schema(implementation = CapacitacionDTO.class))),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @GetMapping("/filtros")
    public ResponseEntity<Page<CapacitacionDTO>> filtrar(
            @RequestParam(required = false) Long idCurso,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta,
            @RequestParam(required = false) Boolean certificado,
            Pageable pageable
    ) {
        return ResponseEntity.ok(service.filtrar(idCurso, desde, hasta, certificado, pageable));
    }
}