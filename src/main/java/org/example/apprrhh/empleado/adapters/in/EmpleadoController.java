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
import org.example.apprrhh.empleado.application.dto.EmpleadoAuditoriaResponse;
import org.example.apprrhh.empleado.application.EmpleadoAuditoriaService;
import org.example.apprrhh.empleado.domain.EstadoEmpleado;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/empleados")
@RequiredArgsConstructor
@Tag(name = "Empleado", description = "Gestión de empleados")
@SecurityRequirement(name = "bearerAuth")
@PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
public class EmpleadoController {
    private final EmpleadoService service;
    private final EmpleadoAuditoriaService auditoriaService;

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



    @Operation(summary = "Activar empleado", description = "Activa un empleado suspendido.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Empleado activado"),
        @ApiResponse(responseCode = "404", description = "No encontrado"),
        @ApiResponse(responseCode = "400", description = "Solicitud inválida")
    })
    @PatchMapping("/{id}/activar")
    public ResponseEntity<EmpleadoDTO> activar(@PathVariable Long id) {
        return ResponseEntity.ok(service.activar(id));
    }

    @Operation(summary = "Suspender empleado", description = "Suspende un empleado vigente.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Empleado suspendido"),
        @ApiResponse(responseCode = "404", description = "No encontrado"),
        @ApiResponse(responseCode = "400", description = "Solicitud inválida")
    })
    @PatchMapping("/{id}/suspender")
    public ResponseEntity<EmpleadoDTO> suspender(@PathVariable Long id) {
        return ResponseEntity.ok(service.suspender(id));
    }

    @Operation(summary = "Retirar empleado", description = "Retira un empleado (eliminación lógica).")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Empleado retirado"),
        @ApiResponse(responseCode = "404", description = "No encontrado"),
        @ApiResponse(responseCode = "400", description = "Solicitud inválida")
    })
    @PatchMapping("/{id}/retirar")
    public ResponseEntity<EmpleadoDTO> retirar(@PathVariable Long id) {
        return ResponseEntity.ok(service.retirar(id));
    }

    @Operation(summary = "Eliminar lógicamente empleado", description = "Marca al empleado como retirado (eliminación lógica).")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Empleado eliminado lógicamente"),
        @ApiResponse(responseCode = "404", description = "No encontrado"),
        @ApiResponse(responseCode = "400", description = "Solicitud inválida")
    })
    @PatchMapping("/{id}/eliminar")
    public ResponseEntity<Void> eliminarLogico(@PathVariable Long id) {
        service.eliminarLogico(id);
        return ResponseEntity.ok().build();
    }

    @Operation(summary = "Cambiar estado de empleado", description = "Cambia el estado de un empleado a VIGENTE, SUSPENDIDO o RETIRADO.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Estado cambiado"),
        @ApiResponse(responseCode = "404", description = "No encontrado"),
        @ApiResponse(responseCode = "400", description = "Solicitud inválida")
    })
    @PatchMapping("/{id}/estado")
    public ResponseEntity<Void> cambiarEstado(@PathVariable Long id, @RequestParam EstadoEmpleado estado) {
        service.cambiarEstado(id, estado);
        return ResponseEntity.ok().build();
    }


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


    @Operation(summary = "Historial de auditoría de empleado",
               description = "Obtiene el historial completo de cambios de un empleado específico")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Historial obtenido exitosamente"),
        @ApiResponse(responseCode = "401", description = "No autorizado"),
        @ApiResponse(responseCode = "403", description = "Acceso denegado - Solo administradores"),
        @ApiResponse(responseCode = "404", description = "Empleado no encontrado")
    })
    @GetMapping("/{id}/auditoria")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<EmpleadoAuditoriaResponse>> obtenerHistorialAuditoria(
            @Parameter(description = "ID del empleado", required = true)
            @PathVariable Long id) {
        List<EmpleadoAuditoriaResponse> historial = auditoriaService.obtenerAuditoriaPorEmpleado(id);
        return ResponseEntity.ok(historial);
    }

    @Operation(summary = "Historial de auditoría paginado",
               description = "Obtiene el historial de cambios de un empleado con paginación")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Historial paginado obtenido exitosamente"),
        @ApiResponse(responseCode = "401", description = "No autorizado"),
        @ApiResponse(responseCode = "403", description = "Acceso denegado - Solo administradores")
    })
    @GetMapping("/{id}/auditoria/paginado")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Page<EmpleadoAuditoriaResponse>> obtenerHistorialAuditoriaPaginado(
            @Parameter(description = "ID del empleado", required = true)
            @PathVariable Long id,
            @Parameter(description = "Parámetros de paginación")
            Pageable pageable) {
        Page<EmpleadoAuditoriaResponse> historial = auditoriaService.obtenerAuditoriaPorEmpleadoConPaginacion(id, pageable);
        return ResponseEntity.ok(historial);
    }

    @Operation(summary = "Auditoría por rango de fechas",
               description = "Obtiene auditoría de empleados en un rango de fechas específico")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Auditoría obtenida exitosamente"),
        @ApiResponse(responseCode = "400", description = "Parámetros de fecha inválidos"),
        @ApiResponse(responseCode = "401", description = "No autorizado"),
        @ApiResponse(responseCode = "403", description = "Acceso denegado - Solo administradores")
    })
    @GetMapping("/auditoria")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<EmpleadoAuditoriaResponse>> obtenerAuditoriaPorFechas(
            @Parameter(description = "Fecha de inicio (yyyy-MM-dd'T'HH:mm:ss)", required = true)
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime desde,
            @Parameter(description = "Fecha de fin (yyyy-MM-dd'T'HH:mm:ss)", required = true)
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime hasta) {
        List<EmpleadoAuditoriaResponse> auditoria = auditoriaService.obtenerAuditoriaPorFechas(desde, hasta);
        return ResponseEntity.ok(auditoria);
    }

    @Operation(summary = "Auditoría por empleado y fechas",
               description = "Obtiene auditoría de un empleado específico en un rango de fechas")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Auditoría obtenida exitosamente"),
        @ApiResponse(responseCode = "400", description = "Parámetros inválidos"),
        @ApiResponse(responseCode = "401", description = "No autorizado"),
        @ApiResponse(responseCode = "403", description = "Acceso denegado - Solo administradores")
    })
    @GetMapping("/{id}/auditoria/fechas")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<EmpleadoAuditoriaResponse>> obtenerAuditoriaPorEmpleadoYFechas(
            @Parameter(description = "ID del empleado", required = true)
            @PathVariable Long id,
            @Parameter(description = "Fecha de inicio", required = true)
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime desde,
            @Parameter(description = "Fecha de fin", required = true)
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime hasta) {
        List<EmpleadoAuditoriaResponse> auditoria = auditoriaService.obtenerAuditoriaPorEmpleadoYFechas(id, desde, hasta);
        return ResponseEntity.ok(auditoria);
    }

    @Operation(summary = "Auditoría por acción",
               description = "Obtiene auditoría de empleados filtrada por tipo de acción")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Auditoría obtenida exitosamente"),
        @ApiResponse(responseCode = "400", description = "Acción inválida"),
        @ApiResponse(responseCode = "401", description = "No autorizado"),
        @ApiResponse(responseCode = "403", description = "Acceso denegado - Solo administradores")
    })
    @GetMapping("/auditoria/accion")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<EmpleadoAuditoriaResponse>> obtenerAuditoriaPorAccion(
            @Parameter(description = "Tipo de acción (CREATE, UPDATE, DELETE)", required = true)
            @RequestParam String accion) {
        List<EmpleadoAuditoriaResponse> auditoria = auditoriaService.obtenerAuditoriaPorAccion(accion);
        return ResponseEntity.ok(auditoria);
    }

    @Operation(summary = "Auditoría por usuario",
               description = "Obtiene auditoría de empleados filtrada por usuario que realizó los cambios")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Auditoría obtenida exitosamente"),
        @ApiResponse(responseCode = "401", description = "No autorizado"),
        @ApiResponse(responseCode = "403", description = "Acceso denegado - Solo administradores")
    })
    @GetMapping("/auditoria/usuario")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<EmpleadoAuditoriaResponse>> obtenerAuditoriaPorUsuario(
            @Parameter(description = "Nombre de usuario", required = true)
            @RequestParam String usuario) {
        List<EmpleadoAuditoriaResponse> auditoria = auditoriaService.obtenerAuditoriaPorUsuario(usuario);
        return ResponseEntity.ok(auditoria);
    }

    @Operation(summary = "Actualizar empleado", description = "Actualiza los datos de un empleado existente")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Empleado actualizado"),
        @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
        @ApiResponse(responseCode = "401", description = "No autorizado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "404", description = "Empleado no encontrado"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @PutMapping("/{id}")
    public ResponseEntity<EmpleadoDTO> update(@PathVariable Long id, @RequestBody @Valid EmpleadoRequest req) {
        return ResponseEntity.ok(service.update(id, req));
    }
}
