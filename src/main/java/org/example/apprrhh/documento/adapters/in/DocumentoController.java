package org.example.apprrhh.documento.adapters.in;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import lombok.RequiredArgsConstructor;
import org.example.apprrhh.documento.application.DocumentoService;
import org.example.apprrhh.documento.application.DocumentoAuditoriaService;
import org.example.apprrhh.documento.application.dto.DocumentoDTO;
import org.example.apprrhh.documento.application.dto.DocumentoRequest;
import org.example.apprrhh.documento.application.dto.DocumentoAuditoriaResponse;
import org.example.apprrhh.documento.domain.TipoDocumento;
import org.springframework.data.domain.*;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/documentos")
@RequiredArgsConstructor
@Tag(name = "Documento", description = "Gestión de documentos")
@SecurityRequirement(name = "bearerAuth")
@PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
public class DocumentoController {

    private final DocumentoService service;
    private final DocumentoAuditoriaService auditoriaService;

    @Operation(summary = "Crear documento", description = "Crea un nuevo documento")
    @ApiResponses({ @ApiResponse(responseCode = "201", description = "Creado") })
    @PostMapping
    public ResponseEntity<DocumentoDTO> crear(
            @RequestBody(description = "Datos del documento",
                required = true,
                content = @Content(schema = @Schema(implementation = DocumentoRequest.class)))
            @org.springframework.web.bind.annotation.RequestBody DocumentoRequest request) {
        return ResponseEntity.ok(service.crear(request));
    }

    @Operation(summary = "Obtener documento", description = "Obtiene un documento por ID")
    @ApiResponses({ @ApiResponse(responseCode = "200", description = "OK"), @ApiResponse(responseCode = "404", description = "No encontrado") })
    @GetMapping("/{id}")
    public ResponseEntity<DocumentoDTO> obtener(@Parameter(description = "ID del documento", required = true) @PathVariable Long id) {
        return ResponseEntity.ok(service.obtener(id));
    }

    @Operation(summary = "Actualizar documento", description = "Actualiza un documento existente")
    @ApiResponses({ @ApiResponse(responseCode = "200", description = "Actualizado"), @ApiResponse(responseCode = "404", description = "No encontrado") })
    @PutMapping("/{id}")
    public ResponseEntity<DocumentoDTO> actualizar(@Parameter(description = "ID del documento", required = true) @PathVariable Long id, @RequestBody(description = "Datos del documento", required = true, content = @Content(schema = @Schema(implementation = DocumentoRequest.class))) @org.springframework.web.bind.annotation.RequestBody DocumentoRequest request) {
        return ResponseEntity.ok(service.actualizar(id, request));
    }

    @Operation(summary = "Eliminar documento", description = "Elimina un documento por ID")
    @ApiResponses({ @ApiResponse(responseCode = "204", description = "Eliminado") })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@Parameter(description = "ID del documento", required = true) @PathVariable Long id) {
        service.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Listar por empleado", description = "Lista documentos por empleado")
    @ApiResponses({ @ApiResponse(responseCode = "200", description = "OK") })
    @GetMapping("/empleado/{idEmpleado}")
    public ResponseEntity<Page<DocumentoDTO>> listarPorEmpleado(@Parameter(description = "ID del empleado", required = true) @PathVariable Long idEmpleado, @Parameter(description = "Parámetros de paginación") Pageable pageable) {
        return ResponseEntity.ok(service.listarPorEmpleado(idEmpleado, pageable));
    }

    @Operation(summary = "Listar por tipo", description = "Lista documentos por tipo")
    @ApiResponses({ @ApiResponse(responseCode = "200", description = "OK") })
    @GetMapping("/tipo/{tipo}")
    public ResponseEntity<Page<DocumentoDTO>> listarPorTipo(@Parameter(description = "Tipo de documento", required = true) @PathVariable TipoDocumento tipo, @Parameter(description = "Parámetros de paginación") Pageable pageable) {
        return ResponseEntity.ok(service.listarPorTipo(tipo, pageable));
    }

    @Operation(summary = "Obtener documento (detallado)", description = "Obtiene un documento por ID con validación de usuario/rol")
    @ApiResponses({ @ApiResponse(responseCode = "200", description = "OK"), @ApiResponse(responseCode = "404", description = "No encontrado") })
    @GetMapping("/{id}/detalle")
    public ResponseEntity<DocumentoDTO> obtenerPorId(
            @Parameter(description = "ID del documento", required = true) @PathVariable Long id,
            @Parameter(description = "ID del usuario", required = true) @RequestParam Long usuarioId,
            @Parameter(description = "Rol del usuario", required = true) @RequestParam String rol) {
        return ResponseEntity.ok(service.obtenerPorId(id, usuarioId, rol));
    }

    @Operation(summary = "Listar documentos", description = "Lista documentos con filtros de usuario/rol")
    @ApiResponses({ @ApiResponse(responseCode = "200", description = "OK") })
    @GetMapping
    public ResponseEntity<Page<DocumentoDTO>> listar(
            @Parameter(description = "ID del usuario", required = true) @RequestParam Long usuarioId,
            @Parameter(description = "Rol del usuario", required = true) @RequestParam String rol,
            @Parameter(description = "Parámetros de paginación") Pageable pageable) {
        return ResponseEntity.ok(service.listar(usuarioId, rol, pageable));
    }

    // ==== AUDITORÍA - Solo para Administradores ====

    @Operation(summary = "Historial de auditoría de documento",
               description = "Obtiene el historial completo de cambios de un documento específico")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Historial obtenido exitosamente"),
        @ApiResponse(responseCode = "401", description = "No autorizado"),
        @ApiResponse(responseCode = "403", description = "Acceso denegado - Solo administradores"),
        @ApiResponse(responseCode = "404", description = "Documento no encontrado")
    })
    @GetMapping("/{id}/auditoria")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<DocumentoAuditoriaResponse>> obtenerHistorialAuditoria(
            @Parameter(description = "ID del documento", required = true)
            @PathVariable Long id) {
        List<DocumentoAuditoriaResponse> historial = auditoriaService.obtenerAuditoriaPorDocumento(id);
        return ResponseEntity.ok(historial);
    }

    @Operation(summary = "Historial de auditoría paginado",
               description = "Obtiene el historial de cambios de un documento con paginación")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Historial paginado obtenido exitosamente"),
        @ApiResponse(responseCode = "401", description = "No autorizado"),
        @ApiResponse(responseCode = "403", description = "Acceso denegado - Solo administradores")
    })
    @GetMapping("/{id}/auditoria/paginado")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Page<DocumentoAuditoriaResponse>> obtenerHistorialAuditoriaPaginado(
            @Parameter(description = "ID del documento", required = true)
            @PathVariable Long id,
            @Parameter(description = "Parámetros de paginación")
            Pageable pageable) {
        Page<DocumentoAuditoriaResponse> historial = auditoriaService.obtenerAuditoriaPorDocumentoConPaginacion(id, pageable);
        return ResponseEntity.ok(historial);
    }

    @Operation(summary = "Auditoría por rango de fechas",
               description = "Obtiene auditoría de documentos en un rango de fechas específico")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Auditoría obtenida exitosamente"),
        @ApiResponse(responseCode = "400", description = "Parámetros de fecha inválidos"),
        @ApiResponse(responseCode = "401", description = "No autorizado"),
        @ApiResponse(responseCode = "403", description = "Acceso denegado - Solo administradores")
    })
    @GetMapping("/auditoria")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<DocumentoAuditoriaResponse>> obtenerAuditoriaPorFechas(
            @Parameter(description = "Fecha de inicio (yyyy-MM-dd'T'HH:mm:ss)", required = true)
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime desde,
            @Parameter(description = "Fecha de fin (yyyy-MM-dd'T'HH:mm:ss)", required = true)
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime hasta) {
        List<DocumentoAuditoriaResponse> auditoria = auditoriaService.obtenerAuditoriaPorFechas(desde, hasta);
        return ResponseEntity.ok(auditoria);
    }

    @Operation(summary = "Auditoría por documento y fechas",
               description = "Obtiene auditoría de un documento específico en un rango de fechas")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Auditoría obtenida exitosamente"),
        @ApiResponse(responseCode = "400", description = "Parámetros inválidos"),
        @ApiResponse(responseCode = "401", description = "No autorizado"),
        @ApiResponse(responseCode = "403", description = "Acceso denegado - Solo administradores")
    })
    @GetMapping("/{id}/auditoria/fechas")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<DocumentoAuditoriaResponse>> obtenerAuditoriaPorDocumentoYFechas(
            @Parameter(description = "ID del documento", required = true)
            @PathVariable Long id,
            @Parameter(description = "Fecha de inicio", required = true)
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime desde,
            @Parameter(description = "Fecha de fin", required = true)
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime hasta) {
        List<DocumentoAuditoriaResponse> auditoria = auditoriaService.obtenerAuditoriaPorDocumentoYFechas(id, desde, hasta);
        return ResponseEntity.ok(auditoria);
    }

    @Operation(summary = "Auditoría por acción",
               description = "Obtiene auditoría de documentos filtrada por tipo de acción")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Auditoría obtenida exitosamente"),
        @ApiResponse(responseCode = "400", description = "Acción inválida"),
        @ApiResponse(responseCode = "401", description = "No autorizado"),
        @ApiResponse(responseCode = "403", description = "Acceso denegado - Solo administradores")
    })
    @GetMapping("/auditoria/accion")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<DocumentoAuditoriaResponse>> obtenerAuditoriaPorAccion(
            @Parameter(description = "Tipo de acción (CREATE, UPDATE, DELETE)", required = true)
            @RequestParam String accion) {
        List<DocumentoAuditoriaResponse> auditoria = auditoriaService.obtenerAuditoriaPorAccion(accion);
        return ResponseEntity.ok(auditoria);
    }

    @Operation(summary = "Auditoría por usuario",
               description = "Obtiene auditoría de documentos filtrada por usuario que realizó los cambios")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Auditoría obtenida exitosamente"),
        @ApiResponse(responseCode = "401", description = "No autorizado"),
        @ApiResponse(responseCode = "403", description = "Acceso denegado - Solo administradores")
    })
    @GetMapping("/auditoria/usuario")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<DocumentoAuditoriaResponse>> obtenerAuditoriaPorUsuario(
            @Parameter(description = "Nombre de usuario", required = true)
            @RequestParam String usuario) {
        List<DocumentoAuditoriaResponse> auditoria = auditoriaService.obtenerAuditoriaPorUsuario(usuario);
        return ResponseEntity.ok(auditoria);
    }
}