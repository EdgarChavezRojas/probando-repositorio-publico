package org.example.apprrhh.empleado.adapters.in;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.Parameter;
import lombok.RequiredArgsConstructor;
import org.example.apprrhh.empleado.application.EmpleadoService;
import org.example.apprrhh.empleado.application.dto.EmpleadoDTO;
import org.example.apprrhh.empleado.application.dto.EmpleadoRequest;
import org.example.apprrhh.empleado.domain.EstadoEmpleado;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;


@RestController
@RequestMapping("/api/empleados")
@RequiredArgsConstructor
@Tag(name = "Empleado", description = "Gestión de empleados")
@SecurityRequirement(name = "bearerAuth")
public class EmpleadoController {
    private final EmpleadoService service;

    // ==== CRUD ====
    @Operation(summary = "Crear empleado", description = "Crea un nuevo empleado")
    @ApiResponses({ @ApiResponse(responseCode = "201", description = "Creado"),
            @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
            @ApiResponse(responseCode = "401", description = "No autorizado"),
            @ApiResponse(responseCode = "403", description = "Prohibido"),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @PostMapping
    public ResponseEntity<EmpleadoDTO> crear(@Parameter(description = "Cuerpo del empleado") @RequestBody @Valid EmpleadoRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.crear(req));
    }

    @Operation(summary = "Obtener empleado", description = "Obtiene un empleado por ID")
    @ApiResponses({ @ApiResponse(responseCode = "200", description = "OK"),
            @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
            @ApiResponse(responseCode = "401", description = "No autorizado"),
            @ApiResponse(responseCode = "403", description = "Prohibido"),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor") })
    @GetMapping("/{id}")
    public ResponseEntity<EmpleadoDTO> obtener(@Parameter(description = "ID del empleado", required = true) @PathVariable Long id) {
        return ResponseEntity.ok(service.obtener(id));
    }

    @Operation(summary = "Listar empleados", description = "Lista paginada de empleados")
    @ApiResponses({ @ApiResponse(responseCode = "200", description = "OK") ,
            @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
            @ApiResponse(responseCode = "401", description = "No autorizado"),
            @ApiResponse(responseCode = "403", description = "Prohibido"),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor")})
    @GetMapping
    public ResponseEntity<Page<EmpleadoDTO>> listar(@Parameter(description = "Parámetros de paginación") Pageable pageable) {
        return ResponseEntity.ok(service.listar(pageable));
    }

    @Operation(summary = "Eliminar empleado", description = "Elimina un empleado por ID")
    @ApiResponses({ @ApiResponse(responseCode = "204", description = "Eliminado"),
            @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
            @ApiResponse(responseCode = "401", description = "No autorizado"),
            @ApiResponse(responseCode = "403", description = "Prohibido"),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor")})
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@Parameter(description = "ID del empleado", required = true) @PathVariable Long id) {
        service.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    // ==== Negocio ====
    @Operation(summary = "Activar empleado", description = "Activa un empleado")
    @ApiResponses({ @ApiResponse(responseCode = "200", description = "OK") ,
            @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
            @ApiResponse(responseCode = "401", description = "No autorizado"),
            @ApiResponse(responseCode = "403", description = "Prohibido"),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor")})
    @PostMapping("/{id}/activar")
    public ResponseEntity<EmpleadoDTO> activar(@Parameter(description = "ID del empleado", required = true) @PathVariable Long id) {
        return ResponseEntity.ok(service.activar(id));
    }

    @Operation(summary = "Suspender empleado", description = "Suspende un empleado")
    @ApiResponses({ @ApiResponse(responseCode = "200", description = "OK") ,
            @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
            @ApiResponse(responseCode = "401", description = "No autorizado"),
            @ApiResponse(responseCode = "403", description = "Prohibido"),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor")})
    @PostMapping("/{id}/suspender")
    public ResponseEntity<EmpleadoDTO> suspender(@Parameter(description = "ID del empleado", required = true) @PathVariable Long id) {
        return ResponseEntity.ok(service.suspender(id));
    }

    @Operation(summary = "Retirar empleado", description = "Retira un empleado")
    @ApiResponses({ @ApiResponse(responseCode = "200", description = "OK") ,
            @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
            @ApiResponse(responseCode = "401", description = "No autorizado"),
            @ApiResponse(responseCode = "403", description = "Prohibido"),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor")})
    @PostMapping("/{id}/retirar")
    public ResponseEntity<EmpleadoDTO> retirar(@Parameter(description = "ID del empleado", required = true) @PathVariable Long id) {
        return ResponseEntity.ok(service.retirar(id));
    }

    // ==== Búsquedas ====
    @Operation(summary = "Buscar por departamento", description = "Busca empleados por nombre de departamento")
    @ApiResponses({ @ApiResponse(responseCode = "200", description = "OK"),
            @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
            @ApiResponse(responseCode = "401", description = "No autorizado"),
            @ApiResponse(responseCode = "403", description = "Prohibido"),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor")})
    @GetMapping("/buscar/departamento")
    public ResponseEntity<Page<EmpleadoDTO>> buscarPorDepartamento(@Parameter(description = "Nombre del departamento", required = true) @RequestParam String nombre, @Parameter(description = "Parámetros de paginación") Pageable pageable) {
        return ResponseEntity.ok(service.buscarPorDepartamento(nombre, pageable));
    }

    @Operation(summary = "Buscar por sucursal", description = "Busca empleados por nombre de sucursal")
    @ApiResponses({ @ApiResponse(responseCode = "200", description = "OK"),
            @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
            @ApiResponse(responseCode = "401", description = "No autorizado"),
            @ApiResponse(responseCode = "403", description = "Prohibido"),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor")})
    @GetMapping("/buscar/sucursal")
    public ResponseEntity<Page<EmpleadoDTO>> buscarPorSucursal(@Parameter(description = "Nombre de la sucursal", required = true) @RequestParam String nombre, @Parameter(description = "Parámetros de paginación") Pageable pageable) {
        return ResponseEntity.ok(service.buscarPorSucursal(nombre, pageable));
    }

    @Operation(summary = "Buscar por documento", description = "Busca empleados por número de documento")
    @ApiResponses({ @ApiResponse(responseCode = "200", description = "OK"),
            @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
            @ApiResponse(responseCode = "401", description = "No autorizado"),
            @ApiResponse(responseCode = "403", description = "Prohibido"),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor")})
    @GetMapping("/buscar/documento")
    public ResponseEntity<Page<EmpleadoDTO>> buscarPorNroDoc(@Parameter(description = "Número de documento", required = true) @RequestParam String nroDoc, @Parameter(description = "Parámetros de paginación") Pageable pageable) {
        return ResponseEntity.ok(service.buscarPorNroDoc(nroDoc, pageable));
    }

    @Operation(summary = "Listar por estado", description = "Lista empleados por estado")
    @ApiResponses({ @ApiResponse(responseCode = "200", description = "OK"),
            @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
            @ApiResponse(responseCode = "401", description = "No autorizado"),
            @ApiResponse(responseCode = "403", description = "Prohibido"),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor")})
    @GetMapping("/estado/{estado}")
    public ResponseEntity<Page<EmpleadoDTO>> listarPorEstado(@Parameter(description = "Estado del empleado", required = true) @PathVariable EstadoEmpleado estado, @Parameter(description = "Parámetros de paginación") Pageable pageable) {
        var result = service.buscarPorEstado(estado, pageable);
        return ResponseEntity.ok(result);
    }
}