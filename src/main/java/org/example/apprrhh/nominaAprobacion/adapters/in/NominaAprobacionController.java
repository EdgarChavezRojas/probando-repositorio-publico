package org.example.apprrhh.nominaAprobacion.adapters.in;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.Parameter;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.apprrhh.nominaAprobacion.application.NominaAprobacionService;
import org.example.apprrhh.nominaAprobacion.application.dto.NominaAprobacionDTO;
import org.example.apprrhh.nominaAprobacion.application.dto.NominaAprobacionRequest;
import org.example.apprrhh.nominaAprobacion.application.dto.NominaAprobacionUpdateRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/nomina-aprobacion")
@RequiredArgsConstructor
@Tag(name = "NóminaAprobación", description = "Gestión de aprobaciones de nómina")
@SecurityRequirement(name = "bearerAuth")
@PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
public class NominaAprobacionController {

    private final NominaAprobacionService service;


    @Operation(summary = "Crear aprobación", description = "Crea una aprobación de nómina")
    @ApiResponses({ @ApiResponse(responseCode = "201", description = "Creada"),
            @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
            @ApiResponse(responseCode = "401", description = "No autorizado"),
            @ApiResponse(responseCode = "403", description = "Prohibido"),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor")})
    @PostMapping
    public ResponseEntity<NominaAprobacionDTO> crear(@Parameter(description = "Cuerpo de la aprobación") @Valid @RequestBody NominaAprobacionRequest request) {
        var dto = service.crear(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(dto);
    }

    @Operation(summary = "Actualizar aprobación", description = "Actualiza una aprobación de nómina")
    @ApiResponses({ @ApiResponse(responseCode = "200", description = "Actualizada"), @ApiResponse(responseCode = "404", description = "No encontrada"),
            @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
            @ApiResponse(responseCode = "401", description = "No autorizado"),
            @ApiResponse(responseCode = "403", description = "Prohibido"),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor")})
    @PutMapping("/{id}")
    public ResponseEntity<NominaAprobacionDTO> actualizar(
            @Parameter(description = "ID de la aprobación", required = true) @PathVariable Long id,
            @Parameter(description = "Cuerpo de actualización") @Valid @RequestBody NominaAprobacionUpdateRequest request) {
        return ResponseEntity.ok(service.actualizar(id, request));
    }

    @Operation(summary = "Eliminar aprobación", description = "Elimina una aprobación por ID")
    @ApiResponses({ @ApiResponse(responseCode = "204", description = "Eliminada"),
            @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
            @ApiResponse(responseCode = "401", description = "No autorizado"),
            @ApiResponse(responseCode = "403", description = "Prohibido"),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor")})
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@Parameter(description = "ID de la aprobación a eliminar", required = true) @PathVariable Long id) {
        service.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Obtener aprobación", description = "Obtiene una aprobación por ID")
    @ApiResponses({ @ApiResponse(responseCode = "200", description = "OK"), @ApiResponse(responseCode = "404", description = "No encontrada"),
            @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
            @ApiResponse(responseCode = "401", description = "No autorizado"),
            @ApiResponse(responseCode = "403", description = "Prohibido"),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor")})
    @GetMapping("/{id}")
    public ResponseEntity<NominaAprobacionDTO> obtener(@Parameter(description = "ID de la aprobación", required = true) @PathVariable Long id) {
        return ResponseEntity.ok(service.obtenerPorId(id));
    }

    @Operation(summary = "Listar aprobaciones", description = "Lista paginada de aprobaciones")
    @ApiResponses({ @ApiResponse(responseCode = "200", description = "OK"),
            @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
            @ApiResponse(responseCode = "401", description = "No autorizado"),
            @ApiResponse(responseCode = "403", description = "Prohibido"),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor")})
    @GetMapping
    public ResponseEntity<Page<NominaAprobacionDTO>> listar(@Parameter(description = "Parámetros de paginación") Pageable pageable) {
        return ResponseEntity.ok(service.listar(pageable));
    }

    @Operation(summary = "Listar por nómina", description = "Lista aprobaciones por ID de nómina")
    @ApiResponses({ @ApiResponse(responseCode = "200", description = "OK"),
            @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
            @ApiResponse(responseCode = "401", description = "No autorizado"),
            @ApiResponse(responseCode = "403", description = "Prohibido"),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor")})
    @GetMapping("/nomina/{idNomina}")
    public ResponseEntity<Page<NominaAprobacionDTO>> listarPorNomina(
            @Parameter(description = "ID de la nómina", required = true) @PathVariable Long idNomina, @Parameter(description = "Parámetros de paginación") Pageable pageable) {
        return ResponseEntity.ok(service.listarPorNomina(idNomina, pageable));
    }
    @Operation(summary = "Filtrar por usuario y fecha", description = "Lista aprobaciones por usuario y rango de fecha")
    @ApiResponses({ @ApiResponse(responseCode = "200", description = "OK"),
            @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
            @ApiResponse(responseCode = "401", description = "No autorizado"),
            @ApiResponse(responseCode = "403", description = "Prohibido"),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor")})
    @GetMapping("/usuario/{idUsuario}/filtro-fecha")
    public ResponseEntity<Page<NominaAprobacionDTO>> filtrarPorUsuarioYFecha(
            @Parameter(description = "ID del usuario", required = true) @PathVariable Long idUsuario,
            @Parameter(description = "Desde (ISO-8601)") @RequestParam(value = "desde", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime desde,
            @Parameter(description = "Hasta (ISO-8601)") @RequestParam(value = "hasta", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime hasta,
            @Parameter(description = "Parámetros de paginación") Pageable pageable) {

        return ResponseEntity.ok(service.filtrarPorUsuarioYFecha(idUsuario, desde, hasta, pageable));
    }
}