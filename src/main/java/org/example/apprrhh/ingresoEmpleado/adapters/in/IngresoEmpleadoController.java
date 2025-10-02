package org.example.apprrhh.ingresoEmpleado.adapters.in;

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
import org.example.apprrhh.ingresoEmpleado.application.IngresoEmpleadoService;
import org.example.apprrhh.ingresoEmpleado.application.dto.IngresoEmpleadoDTO;
import org.example.apprrhh.ingresoEmpleado.application.dto.IngresoEmpleadoRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/ingreso-empleado")
@RequiredArgsConstructor
@Tag(name = "IngresoEmpleado", description = "Gestión de ingresos de empleado")
@SecurityRequirement(name = "bearerAuth")
@PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
public class IngresoEmpleadoController {

    private final IngresoEmpleadoService service;

    @Operation(summary = "Crear ingreso", description = "Crea un nuevo ingreso de empleado")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "OK"),
        @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @PostMapping
    public ResponseEntity<IngresoEmpleadoDTO> crear(
            @RequestBody(description = "Datos del ingreso",
                required = true,
                content = @Content(schema = @Schema(implementation = IngresoEmpleadoRequest.class)))
            @org.springframework.web.bind.annotation.RequestBody @Valid IngresoEmpleadoRequest request) {
        return ResponseEntity.ok(service.crear(request));
    }

    @Operation(summary = "Actualizar ingreso", description = "Actualiza un ingreso existente")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Actualizado"),
        @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "404", description = "No encontrado"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @PutMapping("/{id}")
    public ResponseEntity<IngresoEmpleadoDTO> actualizar(
                                                         @Parameter(description = "ID del ingreso", required = true) @PathVariable Long id,
                                                         @RequestBody(description = "Datos del ingreso",
                required = true,
                content = @Content(schema = @Schema(implementation = IngresoEmpleadoRequest.class)))
                                                         @org.springframework.web.bind.annotation.RequestBody @Valid IngresoEmpleadoRequest request) {
        return ResponseEntity.ok(service.actualizar(id, request));
    }

    @Operation(summary = "Aprobar ingreso", description = "Aprueba un ingreso de empleado")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Aprobado"),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "404", description = "No encontrado"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @PostMapping("/{idIngreso}/aprobar")
    public ResponseEntity<IngresoEmpleadoDTO> aprobar(
            @Parameter(description = "ID del ingreso", required = true) @PathVariable Long idIngreso,
            @Parameter(description = "ID del usuario aprobador", required = true) @RequestParam("usuario") Long idUsuario) {
        return ResponseEntity.ok(service.aprobar(idIngreso, idUsuario));
    }

    @Operation(summary = "Rechazar ingreso", description = "Rechaza un ingreso de empleado")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Rechazado"),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "404", description = "No encontrado"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @PostMapping("/{idIngreso}/rechazar")
    public ResponseEntity<IngresoEmpleadoDTO> rechazar(
            @Parameter(description = "ID del ingreso", required = true) @PathVariable Long idIngreso,
            @Parameter(description = "ID del usuario", required = true) @RequestParam("usuario") Long idUsuario) {
        return ResponseEntity.ok(service.rechazar(idIngreso, idUsuario));
    }

    @Operation(summary = "Eliminar ingreso", description = "Elimina un ingreso por ID")
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Eliminado"),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "404", description = "No encontrado"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@Parameter(description = "ID del ingreso", required = true) @PathVariable Long id) {
        service.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Listar ingresos", description = "Lista ingresos paginados")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "OK"),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @GetMapping
    public ResponseEntity<Page<IngresoEmpleadoDTO>> listar(@Parameter(description = "Parámetros de paginación") Pageable pageable) {
        return ResponseEntity.ok(service.listar(pageable));
    }

    @Operation(summary = "Listar por empleado", description = "Lista ingresos por ID de empleado")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "OK"),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @GetMapping("/empleado/{idEmpleado}")
    public ResponseEntity<Page<IngresoEmpleadoDTO>> listarPorEmpleado(
            @Parameter(description = "ID del empleado", required = true) @PathVariable Long idEmpleado,
                                                                      @Parameter(description = "Parámetros de paginación") Pageable pageable) {
        return ResponseEntity.ok(service.listarPorEmpleado(idEmpleado, pageable));
    }

    @Operation(summary = "Listar por periodo", description = "Lista ingresos por periodo (ej. 2025-01)")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "OK"),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @GetMapping("/periodo/{periodo}")
    public ResponseEntity<Page<IngresoEmpleadoDTO>> listarPorPeriodo(
            @Parameter(description = "Periodo AAAA-MM", required = true, example = "2025-01") @PathVariable String periodo,
                                                                     @Parameter(description = "Parámetros de paginación") Pageable pageable) {
        return ResponseEntity.ok(service.listarPorPeriodo(periodo, pageable));
    }

    @Operation(summary = "Obtener por empleado/periodo/tipo", description = "Obtiene un ingreso por empleado, periodo y tipo")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "OK"),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "404", description = "No encontrado"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @GetMapping("/empleado/{idEmpleado}/periodo/{periodo}/tipo/{idTipoIng}")
    public ResponseEntity<IngresoEmpleadoDTO> obtenerPorEmpleadoPeriodoTipo(
            @Parameter(description = "ID del empleado", required = true) @PathVariable Long idEmpleado,
            @Parameter(description = "Periodo AAAA-MM", required = true, example = "2025-01") @PathVariable String periodo,
            @Parameter(description = "ID del tipo de ingreso", required = true) @PathVariable Long idTipoIng) {
        return ResponseEntity.ok(service.obtenerPorEmpleadoPeriodoTipo(idEmpleado, periodo, idTipoIng));
    }
}