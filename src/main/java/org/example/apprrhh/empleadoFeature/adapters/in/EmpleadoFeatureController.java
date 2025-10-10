package org.example.apprrhh.empleadoFeature.adapters.in;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.apprrhh.empleadoFeature.application.EmpleadoFeatureService;
import org.example.apprrhh.empleadoFeature.application.dto.EmpleadoFeatureDTO;
import org.example.apprrhh.empleadoFeature.application.dto.EmpleadoFeatureRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/empleado-feature")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
public class EmpleadoFeatureController {

    private final EmpleadoFeatureService service;

    @Operation(summary = "Crear feature de empleado", description = "Registra un nuevo valor de feature para un empleado")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "OK"),
        @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @PostMapping
    public ResponseEntity<EmpleadoFeatureDTO> crear(@Valid @RequestBody EmpleadoFeatureRequest request) {
        return ResponseEntity.ok(service.crear(request));
    }

    @Operation(summary = "Obtener por empleado y feature", description = "Obtiene el registro de feature por IDs")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "OK"),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "404", description = "No encontrado"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @GetMapping("/{idEmpleado}/{idFeature}")
    public ResponseEntity<EmpleadoFeatureDTO> obtener(@PathVariable Long idEmpleado, @PathVariable Long idFeature) {
        return ResponseEntity.ok(service.obtener(idEmpleado, idFeature));
    }

    @Operation(summary = "Listar", description = "Lista paginada de features de empleados")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "OK"),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @GetMapping
    public ResponseEntity<Page<EmpleadoFeatureDTO>> listar(Pageable pageable) {
        return ResponseEntity.ok(service.listar(pageable));
    }

    @Operation(summary = "Eliminar", description = "Elimina un registro por empleado y feature")
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Eliminado"),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "404", description = "No encontrado"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @DeleteMapping("/{idEmpleado}/{idFeature}")
    public ResponseEntity<Void> eliminar(@PathVariable Long idEmpleado, @PathVariable Long idFeature) {
        service.eliminar(idEmpleado, idFeature);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Obtener último", description = "Obtiene el último valor registrado para un empleado y feature")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "OK"),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "404", description = "No encontrado"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @GetMapping("/{idEmpleado}/{idFeature}/ultimo")
    public ResponseEntity<EmpleadoFeatureDTO> obtenerUltimo(@PathVariable Long idEmpleado, @PathVariable Long idFeature) {
        return service.obtenerUltimoValor(idEmpleado, idFeature)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @Operation(summary = "Filtrar por fechas", description = "Filtra por empleado y rango de fechas")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "OK"),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @GetMapping("/{idEmpleado}/rango")
    public ResponseEntity<Page<EmpleadoFeatureDTO>> filtrarPorEmpleadoYFechas(
            @PathVariable Long idEmpleado,
            @RequestParam LocalDateTime desde,
            @RequestParam LocalDateTime hasta,
            Pageable pageable
    ) {
        return ResponseEntity.ok(service.filtrarPorEmpleadoYFechas(idEmpleado, desde, hasta, pageable));
    }

    @Operation(summary = "Listar por empleado", description = "Lista por ID de empleado")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "OK"),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @GetMapping("/empleado/{idEmpleado}")
    public ResponseEntity<Page<EmpleadoFeatureDTO>> listarPorEmpleado(
            @PathVariable Long idEmpleado,
            Pageable pageable
    ) {
        return ResponseEntity.ok(service.listarPorEmpleado(idEmpleado, pageable));
    }

    @Operation(summary = "Listar por feature", description = "Lista por ID de feature")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "OK"),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @GetMapping("/feature/{idFeature}")
    public ResponseEntity<Page<EmpleadoFeatureDTO>> listarPorFeature(
            @PathVariable Long idFeature,
            Pageable pageable
    ) {
        return ResponseEntity.ok(service.listarPorFeature(idFeature, pageable));
    }

    @Operation(summary = "Actualizar feature de empleado", description = "Actualiza el valor de un feature para un empleado")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Feature actualizado"),
        @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "404", description = "No encontrado"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @PutMapping("/{idEmpleado}/{idFeature}")
    public ResponseEntity<EmpleadoFeatureDTO> actualizar(
            @PathVariable Long idEmpleado,
            @PathVariable Long idFeature,
            @Valid @RequestBody EmpleadoFeatureRequest request) {
        return ResponseEntity.ok(service.actualizar(idEmpleado, idFeature, request));
    }
}