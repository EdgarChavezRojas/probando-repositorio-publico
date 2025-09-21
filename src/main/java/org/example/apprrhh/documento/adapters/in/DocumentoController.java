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
import org.example.apprrhh.documento.application.dto.DocumentoDTO;
import org.example.apprrhh.documento.application.dto.DocumentoRequest;
import org.example.apprrhh.documento.domain.TipoDocumento;
import org.springframework.data.domain.*;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/documentos")
@RequiredArgsConstructor
@Tag(name = "Documento", description = "Gestión de documentos")
@SecurityRequirement(name = "bearerAuth")
public class DocumentoController {

    private final DocumentoService service;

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
}