package org.example.apprrhh.empleadoGrupo.adapters.in;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.apprrhh.empleadoGrupo.application.EmpleadoGrupoService;
import org.example.apprrhh.empleadoGrupo.application.dto.EmpleadoGrupoDTO;
import org.example.apprrhh.empleadoGrupo.application.dto.EmpleadoGrupoRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/empleado-grupo")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
public class EmpleadoGrupoController {

    private final EmpleadoGrupoService service;

    @Operation(summary = "Asignar a grupo", description = "Asigna un empleado a un grupo")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "OK"),
        @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @PostMapping
    public EmpleadoGrupoDTO asignar(@Valid @RequestBody EmpleadoGrupoRequest request) {
        return service.asignar(request);
    }

    @Operation(summary = "Listar por empleado", description = "Lista membresías por ID de empleado")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "OK"),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @GetMapping("/empleado/{idEmpleado}")
    public Page<EmpleadoGrupoDTO> listarPorEmpleado(@PathVariable Long idEmpleado, Pageable pageable) {
        return service.listarPorEmpleado(idEmpleado, pageable);
    }

    @Operation(summary = "Listar por grupo", description = "Lista miembros por ID de grupo")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "OK"),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @GetMapping("/grupo/{idGrupo}")
    public Page<EmpleadoGrupoDTO> listarPorGrupo(@PathVariable Long idGrupo, Pageable pageable) {
        return service.listarPorGrupo(idGrupo, pageable);
    }

    @Operation(summary = "Eliminar membresía", description = "Elimina la membresía de un empleado en un grupo")
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Eliminado"),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "404", description = "No encontrado"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @DeleteMapping("/{idEmpleado}/{idGrupo}")
    public void eliminar(@PathVariable Long idEmpleado, @PathVariable Long idGrupo) {
        service.eliminar(idEmpleado, idGrupo);
    }

    @Operation(summary = "Listar todo", description = "Lista todas las membresías paginadas")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "OK"),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @GetMapping
    public Page<EmpleadoGrupoDTO> listarTodo(Pageable pageable) {
        return service.listarTodo(pageable);
    }

    @Operation(summary = "Actualizar membresía", description = "Actualiza la relación empleado-grupo")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Actualizado"),
        @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "404", description = "No encontrado"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @PutMapping("/{idEmpleado}/{idGrupo}")
    public EmpleadoGrupoDTO update(
            @PathVariable Long idEmpleado,
            @PathVariable Long idGrupo,
            @RequestBody EmpleadoGrupoRequest request
    ) {
        return service.update(idEmpleado, idGrupo, request);
    }
}