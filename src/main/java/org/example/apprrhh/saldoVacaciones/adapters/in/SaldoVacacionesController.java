package org.example.apprrhh.saldoVacaciones.adapters.in;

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
import org.example.apprrhh.saldoVacaciones.application.SaldoVacacionesService;
import org.example.apprrhh.saldoVacaciones.application.dto.SaldoVacacionesDTO;
import org.example.apprrhh.saldoVacaciones.application.dto.SaldoVacacionesRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/saldo-vacaciones")
@RequiredArgsConstructor
@Tag(name = "SaldoVacaciones", description = "Gestión de saldos de vacaciones")
@SecurityRequirement(name = "bearerAuth")
@PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
public class SaldoVacacionesController {

    private final SaldoVacacionesService service;

    @Operation(summary = "Crear saldo", description = "Crea un saldo de vacaciones para un empleado")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Creado"),
        @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
            @ApiResponse(responseCode = "401", description = "No autorizado"),
            @ApiResponse(responseCode = "403", description = "Prohibido"),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @PostMapping
    public ResponseEntity<SaldoVacacionesDTO> crear(
            @RequestBody(description = "Datos del saldo a crear",
                required = true,
                content = @Content(schema = @Schema(implementation = SaldoVacacionesRequest.class)))
            @org.springframework.web.bind.annotation.RequestBody @Valid SaldoVacacionesRequest request) {
        return ResponseEntity.ok(service.crear(request));
    }

    @Operation(summary = "Actualizar saldo", description = "Actualiza un saldo de vacaciones existente")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Actualizado"),
        @ApiResponse(responseCode = "404", description = "No encontrado"),
            @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
            @ApiResponse(responseCode = "401", description = "No autorizado"),
            @ApiResponse(responseCode = "403", description = "Prohibido"),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @PutMapping("/{id}")
    public ResponseEntity<SaldoVacacionesDTO> actualizar(
            @Parameter(description = "ID del saldo a actualizar", required = true)
            @PathVariable Long id,
            @RequestBody(description = "Datos del saldo a actualizar",
                required = true,
                content = @Content(schema = @Schema(implementation = SaldoVacacionesRequest.class)))
            @org.springframework.web.bind.annotation.RequestBody @Valid SaldoVacacionesRequest request) {
        return ResponseEntity.ok(service.actualizar(id, request));
    }

    @Operation(summary = "Eliminar saldo", description = "Elimina un saldo por ID")
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Eliminado"),
        @ApiResponse(responseCode = "404", description = "No encontrado"),
            @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
            @ApiResponse(responseCode = "401", description = "No autorizado"),
            @ApiResponse(responseCode = "403", description = "Prohibido"),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(
            @Parameter(description = "ID del saldo a eliminar", required = true)
            @PathVariable Long id) {
        service.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Obtener saldo", description = "Obtiene un saldo por ID")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "OK"),
        @ApiResponse(responseCode = "404", description = "No encontrado"),
            @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
            @ApiResponse(responseCode = "401", description = "No autorizado"),
            @ApiResponse(responseCode = "403", description = "Prohibido"),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @GetMapping("/{id}")
    public ResponseEntity<SaldoVacacionesDTO> obtenerPorId(
            @Parameter(description = "ID del saldo", required = true)
            @PathVariable Long id) {
        return ResponseEntity.ok(service.obtenerPorId(id));
    }

    @Operation(summary = "Listar saldos", description = "Lista paginada de saldos de vacaciones")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "OK"),
            @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
            @ApiResponse(responseCode = "401", description = "No autorizado"),
            @ApiResponse(responseCode = "403", description = "Prohibido"),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @GetMapping
    public ResponseEntity<Page<SaldoVacacionesDTO>> listar(
            @Parameter(description = "Parámetros de paginación") Pageable pageable) {
        return ResponseEntity.ok(service.listar(pageable));
    }

    @Operation(summary = "Listar por empleado", description = "Lista saldos por ID de empleado")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "OK"),
            @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
            @ApiResponse(responseCode = "401", description = "No autorizado"),
            @ApiResponse(responseCode = "403", description = "Prohibido"),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @GetMapping("/empleado/{idEmpleado}")
    public ResponseEntity<Page<SaldoVacacionesDTO>> listarPorEmpleado(
            @Parameter(description = "ID del empleado", required = true)
            @PathVariable Long idEmpleado,
            @Parameter(description = "Parámetros de paginación") Pageable pageable) {
        return ResponseEntity.ok(service.listarPorEmpleado(idEmpleado, pageable));
    }

    @Operation(summary = "Buscar por empleado y año", description = "Obtiene el saldo de un empleado en un año específico")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "OK"),
        @ApiResponse(responseCode = "404", description = "No encontrado"),
            @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
            @ApiResponse(responseCode = "401", description = "No autorizado"),
            @ApiResponse(responseCode = "403", description = "Prohibido"),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @GetMapping("/empleado/{idEmpleado}/anio/{anio}")
    public ResponseEntity<SaldoVacacionesDTO> buscarPorEmpleadoYAnio(
            @Parameter(description = "ID del empleado", required = true)
            @PathVariable Long idEmpleado,
            @Parameter(description = "Año consultado", required = true, example = "2024")
            @PathVariable Integer anio) {
        return ResponseEntity.ok(service.buscarPorEmpleadoYAnio(idEmpleado, anio));
    }
}