package org.example.apprrhh.empleadoBeneficio.adapters.in;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.example.apprrhh.empleadoBeneficio.application.EmpleadoBeneficioService;
import org.example.apprrhh.empleadoBeneficio.application.dto.EmpleadoBeneficioDTO;
import org.example.apprrhh.empleadoBeneficio.application.dto.EmpleadoBeneficioRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

@RestController
@RequestMapping("/api/empleado-beneficio")
@SecurityRequirement(name = "bearerAuth")
@PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
public class EmpleadoBeneficioController {

    private final EmpleadoBeneficioService service;

    public EmpleadoBeneficioController(EmpleadoBeneficioService service) {
        this.service = service;
    }

    @Operation(summary = "Crear relación empleado-beneficio", description = "Asigna un beneficio a un empleado.")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Creado"),
        @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @PostMapping
    public ResponseEntity<EmpleadoBeneficioDTO> crear(@RequestBody EmpleadoBeneficioRequest request) {
        return new ResponseEntity<>(service.crear(request), HttpStatus.CREATED);
    }

    @Operation(summary = "Obtener relación por IDs", description = "Obtiene el beneficio asignado a un empleado por IDs.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "OK"),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "404", description = "No encontrado"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @GetMapping("/{idEmpleado}/{idBeneficio}")
    public ResponseEntity<EmpleadoBeneficioDTO> obtenerPorId(@PathVariable Long idEmpleado, @PathVariable Long idBeneficio) {
        return service.obtenerPorId(idEmpleado, idBeneficio)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @Operation(summary = "Listar relaciones", description = "Lista paginada de beneficios asignados a empleados.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "OK"),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @GetMapping
    public Page<EmpleadoBeneficioDTO> listar(Pageable pageable) {
        return service.listarTodos(pageable);
    }

    @Operation(summary = "Eliminar relación", description = "Elimina la relación entre un empleado y un beneficio.")
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Eliminado"),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "404", description = "No encontrado"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @DeleteMapping("/{idEmpleado}/{idBeneficio}")
    public ResponseEntity<Void> eliminar(@PathVariable Long idEmpleado, @PathVariable Long idBeneficio) {
        service.eliminar(idEmpleado, idBeneficio);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Actualizar relación", description = "Actualiza datos de la relación empleado-beneficio.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Actualizado"),
        @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "404", description = "No encontrado"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @PutMapping("/{idEmpleado}/{idBeneficio}")
    @Transactional
    public ResponseEntity<EmpleadoBeneficioDTO> update(
            @PathVariable Long idEmpleado,
            @PathVariable Long idBeneficio,
            @RequestBody EmpleadoBeneficioRequest request
    ) {
        EmpleadoBeneficioDTO actualizado = service.update(idEmpleado, idBeneficio, request);
        return ResponseEntity.ok(actualizado);
    }
}
