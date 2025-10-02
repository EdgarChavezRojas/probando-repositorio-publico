package org.example.apprrhh.nomina.adapters.in;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.Parameter;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.apprrhh.nomina.application.NominaService;
import org.example.apprrhh.nomina.application.NominaAuditoriaService;
import org.example.apprrhh.nomina.application.dto.NominaDTO;
import org.example.apprrhh.nomina.application.dto.NominaRequest;
import org.example.apprrhh.nomina.application.dto.NominaAuditoriaResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/nomina")
@RequiredArgsConstructor
@Tag(name = "Nóminas", description = "Gestión de nóminas")
@SecurityRequirement(name = "bearerAuth")
@PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
public class NominaController {

    private final NominaService service;
    private final NominaAuditoriaService auditoriaService;


    @Operation(summary = "Crear nómina", description = "Crea una nueva nómina")
    @ApiResponses({ @ApiResponse(responseCode = "201", description = "Creada"), @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
            @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
            @ApiResponse(responseCode = "401", description = "No autorizado"),
            @ApiResponse(responseCode = "403", description = "Prohibido"),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor")})
    @PostMapping
    public NominaDTO crear(@Parameter(description = "Cuerpo de la nómina") @Valid @RequestBody NominaRequest request) {
        return service.crear(request);
    }

    @Operation(summary = "Actualizar nómina", description = "Actualiza una nómina existente")
    @ApiResponses({ @ApiResponse(responseCode = "200", description = "Actualizada"), @ApiResponse(responseCode = "404", description = "No encontrada"),
            @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
            @ApiResponse(responseCode = "401", description = "No autorizado"),
            @ApiResponse(responseCode = "403", description = "Prohibido"),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor")})
    @PutMapping("/{idNomina}")
    public NominaDTO actualizar(@Parameter(description = "ID de la nómina", required = true) @PathVariable Long idNomina, @Valid @RequestBody NominaRequest request) {
        return service.actualizar(idNomina, request);
    }

    @Operation(summary = "Eliminar nómina", description = "Elimina una nómina por ID")
    @ApiResponses({ @ApiResponse(responseCode = "204", description = "Eliminada"),
            @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
            @ApiResponse(responseCode = "401", description = "No autorizado"),
            @ApiResponse(responseCode = "403", description = "Prohibido"),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor")})
    @DeleteMapping("/{idNomina}")
    public void eliminar(@Parameter(description = "ID de la nómina", required = true) @PathVariable Long idNomina) {
        service.eliminar(idNomina);
    }

    @Operation(summary = "Obtener nómina", description = "Obtiene una nómina por ID")
    @ApiResponses({ @ApiResponse(responseCode = "200", description = "OK"), @ApiResponse(responseCode = "404", description = "No encontrada"),
            @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
            @ApiResponse(responseCode = "401", description = "No autorizado"),
            @ApiResponse(responseCode = "403", description = "Prohibido"),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor")})
    @GetMapping("/{idNomina}")
    public NominaDTO obtener(@Parameter(description = "ID de la nómina", required = true) @PathVariable Long idNomina) {
        return service.obtener(idNomina);
    }

    @Operation(summary = "Listar nóminas", description = "Lista todas las nóminas")
    @ApiResponses({ @ApiResponse(responseCode = "200", description = "OK"),
            @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
            @ApiResponse(responseCode = "401", description = "No autorizado"),
            @ApiResponse(responseCode = "403", description = "Prohibido"),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor")})
    @GetMapping
    public List<NominaDTO> listar() {
        return service.listar();
    }

    /* Buscar por “nombre” → periodo */
    @Operation(summary = "Buscar por periodo", description = "Busca nóminas por periodo")
    @ApiResponses({ @ApiResponse(responseCode = "200", description = "OK"),
            @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
            @ApiResponse(responseCode = "401", description = "No autorizado"),
            @ApiResponse(responseCode = "403", description = "Prohibido"),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor")})
    @GetMapping("/search")
    public List<NominaDTO> buscarPorPeriodo(@Parameter(description = "Periodo de la nómina", example = "2025-01") @RequestParam String periodo) {
        return service.buscarPorPeriodo(periodo);
    }


    @Operation(summary = "Generar nómina", description = "Genera una nómina por ID")
    @ApiResponses({ @ApiResponse(responseCode = "200", description = "Generada"), @ApiResponse(responseCode = "404", description = "No encontrada"),
            @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
            @ApiResponse(responseCode = "401", description = "No autorizado"),
            @ApiResponse(responseCode = "403", description = "Prohibido"),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor")})
    @PostMapping("/{idNomina}/generar")
    public NominaDTO generar(@Parameter(description = "ID de la nómina", required = true) @PathVariable Long idNomina) {
        return service.generar(idNomina);
    }

    @Operation(summary = "Aprobar nómina", description = "Aprueba una nómina por ID")
    @ApiResponses({ @ApiResponse(responseCode = "200", description = "Aprobada"),
            @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
            @ApiResponse(responseCode = "401", description = "No autorizado"),
            @ApiResponse(responseCode = "403", description = "Prohibido"),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor")})
    @PostMapping("/{idNomina}/aprobar")
    public NominaDTO aprobar(@Parameter(description = "ID de la nómina", required = true) @PathVariable Long idNomina) {
        return service.aprobar(idNomina);
    }

    @Operation(summary = "Contabilizar nómina", description = "Contabiliza una nómina por ID")
    @ApiResponses({ @ApiResponse(responseCode = "200", description = "Contabilizada"),
            @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
            @ApiResponse(responseCode = "401", description = "No autorizado"),
            @ApiResponse(responseCode = "403", description = "Prohibido"),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor")})
    @PostMapping("/{idNomina}/contabilizar")
    public NominaDTO contabilizar(@Parameter(description = "ID de la nómina", required = true) @PathVariable Long idNomina) {
        return service.contabilizar(idNomina);
    }

    @Operation(summary = "Revertir nómina", description = "Revierte una nómina por ID")
    @ApiResponses({ @ApiResponse(responseCode = "200", description = "Revertida"),
            @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
            @ApiResponse(responseCode = "401", description = "No autorizado"),
            @ApiResponse(responseCode = "403", description = "Prohibido"),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor")})
    @PostMapping("/{idNomina}/revertir")
    public NominaDTO revertir(@Parameter(description = "ID de la nómina", required = true) @PathVariable Long idNomina) {
        return service.revertir(idNomina);
    }


    @Operation(summary = "Exportar nómina", description = "Exporta una nómina en el formato indicado (PDF/Excel)")
    @ApiResponses({ @ApiResponse(responseCode = "200", description = "OK"), @ApiResponse(responseCode = "400", description = "Formato inválido"),
            @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
            @ApiResponse(responseCode = "401", description = "No autorizado"),
            @ApiResponse(responseCode = "403", description = "Prohibido"),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor")})
    @GetMapping("/{idNomina}/exportar")
    public ResponseEntity<byte[]> exportar(@Parameter(description = "ID de la nómina", required = true) @PathVariable Long idNomina, @Parameter(description = "Formato de exportación", example = "PDF") @RequestParam String formato) {
        var result = service.exportar(idNomina, formato);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + result.fileName())
                .header(HttpHeaders.CONTENT_TYPE, result.contentType())
                .body(result.bytes());
    }

    @Operation(summary = "Historial de auditoría de nomina",
               description = "Obtiene el historial completo de cambios de una nomina específica")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Historial obtenido exitosamente"),
        @ApiResponse(responseCode = "401", description = "No autorizado"),
        @ApiResponse(responseCode = "403", description = "Acceso denegado - Solo administradores"),
        @ApiResponse(responseCode = "404", description = "Nomina no encontrada")
    })
    @GetMapping("/{id}/auditoria")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<NominaAuditoriaResponse>> obtenerHistorialAuditoria(
            @Parameter(description = "ID de la nomina", required = true)
            @PathVariable Long id) {
        List<NominaAuditoriaResponse> historial = auditoriaService.obtenerAuditoriaPorNomina(id);
        return ResponseEntity.ok(historial);
    }

    @Operation(summary = "Historial de auditoría paginado",
               description = "Obtiene el historial de cambios de una nomina con paginación")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Historial paginado obtenido exitosamente"),
        @ApiResponse(responseCode = "401", description = "No autorizado"),
        @ApiResponse(responseCode = "403", description = "Acceso denegado - Solo administradores")
    })
    @GetMapping("/{id}/auditoria/paginado")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Page<NominaAuditoriaResponse>> obtenerHistorialAuditoriaPaginado(
            @Parameter(description = "ID de la nomina", required = true)
            @PathVariable Long id,
            @Parameter(description = "Parámetros de paginación")
            Pageable pageable) {
        Page<NominaAuditoriaResponse> historial = auditoriaService.obtenerAuditoriaPorNominaConPaginacion(id, pageable);
        return ResponseEntity.ok(historial);
    }

    @Operation(summary = "Auditoría por rango de fechas",
               description = "Obtiene auditoría de nominas en un rango de fechas específico")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Auditoría obtenida exitosamente"),
        @ApiResponse(responseCode = "400", description = "Parámetros de fecha inválidos"),
        @ApiResponse(responseCode = "401", description = "No autorizado"),
        @ApiResponse(responseCode = "403", description = "Acceso denegado - Solo administradores")
    })
    @GetMapping("/auditoria")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<NominaAuditoriaResponse>> obtenerAuditoriaPorFechas(
            @Parameter(description = "Fecha de inicio (yyyy-MM-dd'T'HH:mm:ss)", required = true)
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime desde,
            @Parameter(description = "Fecha de fin (yyyy-MM-dd'T'HH:mm:ss)", required = true)
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime hasta) {
        List<NominaAuditoriaResponse> auditoria = auditoriaService.obtenerAuditoriaPorFechas(desde, hasta);
        return ResponseEntity.ok(auditoria);
    }

    @Operation(summary = "Auditoría por nomina y fechas",
               description = "Obtiene auditoría de una nomina específica en un rango de fechas")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Auditoría obtenida exitosamente"),
        @ApiResponse(responseCode = "400", description = "Parámetros inválidos"),
        @ApiResponse(responseCode = "401", description = "No autorizado"),
        @ApiResponse(responseCode = "403", description = "Acceso denegado - Solo administradores")
    })
    @GetMapping("/{id}/auditoria/fechas")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<NominaAuditoriaResponse>> obtenerAuditoriaPorNominaYFechas(
            @Parameter(description = "ID de la nomina", required = true)
            @PathVariable Long id,
            @Parameter(description = "Fecha de inicio", required = true)
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime desde,
            @Parameter(description = "Fecha de fin", required = true)
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime hasta) {
        List<NominaAuditoriaResponse> auditoria = auditoriaService.obtenerAuditoriaPorNominaYFechas(id, desde, hasta);
        return ResponseEntity.ok(auditoria);
    }

    @Operation(summary = "Auditoría por acción",
               description = "Obtiene auditoría de nominas filtrada por tipo de acción")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Auditoría obtenida exitosamente"),
        @ApiResponse(responseCode = "400", description = "Acción inválida"),
        @ApiResponse(responseCode = "401", description = "No autorizado"),
        @ApiResponse(responseCode = "403", description = "Acceso denegado - Solo administradores")
    })
    @GetMapping("/auditoria/accion")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<NominaAuditoriaResponse>> obtenerAuditoriaPorAccion(
            @Parameter(description = "Tipo de acción (CREATE, UPDATE, DELETE)", required = true)
            @RequestParam String accion) {
        List<NominaAuditoriaResponse> auditoria = auditoriaService.obtenerAuditoriaPorAccion(accion);
        return ResponseEntity.ok(auditoria);
    }

    @Operation(summary = "Auditoría por usuario",
               description = "Obtiene auditoría de nominas filtrada por usuario que realizó los cambios")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Auditoría obtenida exitosamente"),
        @ApiResponse(responseCode = "401", description = "No autorizado"),
        @ApiResponse(responseCode = "403", description = "Acceso denegado - Solo administradores")
    })
    @GetMapping("/auditoria/usuario")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<NominaAuditoriaResponse>> obtenerAuditoriaPorUsuario(
            @Parameter(description = "Nombre de usuario", required = true)
            @RequestParam String usuario) {
        List<NominaAuditoriaResponse> auditoria = auditoriaService.obtenerAuditoriaPorUsuario(usuario);
        return ResponseEntity.ok(auditoria);
    }
}