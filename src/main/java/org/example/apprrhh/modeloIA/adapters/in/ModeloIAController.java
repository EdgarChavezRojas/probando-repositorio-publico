package org.example.apprrhh.modeloIA.adapters.in;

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
import lombok.extern.slf4j.Slf4j;
import org.example.apprrhh.modeloIA.application.ModeloIAService;
import org.example.apprrhh.modeloIA.application.dto.ModeloIADTO;
import org.example.apprrhh.modeloIA.application.dto.ModeloIAEstadisticasDTO;
import org.example.apprrhh.modeloIA.application.dto.ModeloIARequest;
import org.example.apprrhh.modeloIA.domain.TipoModelo;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/modelo-ia")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "ModelosIA", description = "Gestión de modelos de IA")
@PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
public class ModeloIAController {

    private final ModeloIAService service;


    @Operation(summary = "Crear modelo IA", description = "Crea un nuevo modelo de IA")
    @ApiResponses({ @ApiResponse(responseCode = "201", description = "Creado"),
            @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
            @ApiResponse(responseCode = "401", description = "No autorizado"),
            @ApiResponse(responseCode = "403", description = "Prohibido"),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor")})
    @PostMapping
    public ResponseEntity<ModeloIADTO> crear(
            @RequestBody(description = "Datos del modelo IA",
                required = true,
                content = @Content(schema = @Schema(implementation = ModeloIARequest.class)))
            @org.springframework.web.bind.annotation.RequestBody @Valid ModeloIARequest request) {
        log.info("📥 Creando modelo IA: {} - versión {}", request.nombre(), request.version());
        ModeloIADTO dto = service.crear(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(dto);
    }
    @Operation(summary = "Rollback de versión", description = "Revierte a una versión anterior del modelo IA")
    @ApiResponses({ @ApiResponse(responseCode = "200", description = "OK"), @ApiResponse(responseCode = "404", description = "No encontrado"),
            @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
            @ApiResponse(responseCode = "401", description = "No autorizado"),
            @ApiResponse(responseCode = "403", description = "Prohibido"),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor")})
    @PostMapping("/{nombre}/rollback/{version}")
    public ResponseEntity<ModeloIADTO> rollback(
            @Parameter(description = "Nombre del modelo", required = true) @PathVariable String nombre,
            @Parameter(description = "Versión a revertir", required = true) @PathVariable String version
    ) {
        return ResponseEntity.ok(service.rollbackVersion(nombre, version));
    }


    @Operation(summary = "Listar modelos IA", description = "Lista paginada de modelos IA")
    @ApiResponses({ @ApiResponse(responseCode = "200", description = "OK"),
            @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
            @ApiResponse(responseCode = "401", description = "No autorizado"),
            @ApiResponse(responseCode = "403", description = "Prohibido"),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor")})
    @GetMapping
    public ResponseEntity<Page<ModeloIADTO>> listar(@Parameter(description = "Parámetros de paginación") Pageable pageable) {
        log.debug("📥 Listando modelos IA con pageable {}", pageable);
        return ResponseEntity.ok(service.listar(pageable));
    }


    @Operation(summary = "Obtener modelo IA", description = "Obtiene un modelo IA por ID")
    @ApiResponses({ @ApiResponse(responseCode = "200", description = "OK"), @ApiResponse(responseCode = "404", description = "No encontrado"),
            @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
            @ApiResponse(responseCode = "401", description = "No autorizado"),
            @ApiResponse(responseCode = "403", description = "Prohibido"),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor")})
    @GetMapping("/{id}")
    public ResponseEntity<ModeloIADTO> obtenerPorId(@Parameter(description = "ID del modelo IA", required = true) @PathVariable Long id) {
        log.debug("📥 Consultando modelo IA con id={}", id);
        return ResponseEntity.ok(service.buscarPorId(id));
    }


    @Operation(summary = "Actualizar modelo IA", description = "Actualiza un modelo IA existente")
    @ApiResponses({ @ApiResponse(responseCode = "200", description = "Actualizado"),
            @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
            @ApiResponse(responseCode = "401", description = "No autorizado"),
            @ApiResponse(responseCode = "403", description = "Prohibido"),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor")})
    @PutMapping("/{id}")
    public ResponseEntity<ModeloIADTO> actualizar(
            @Parameter(description = "ID del modelo IA", required = true) @PathVariable Long id,
            @RequestBody(description = "Cuerpo del modelo IA",
                required = true,
                content = @Content(schema = @Schema(implementation = ModeloIARequest.class)))
            @org.springframework.web.bind.annotation.RequestBody @Valid ModeloIARequest request) {
        log.info("✏️ Actualizando modelo IA id={} con versión {}", id, request.version());
        return ResponseEntity.ok(service.actualizar(id, request));
    }


    @Operation(summary = "Eliminar modelo IA", description = "Elimina un modelo IA por ID")
    @ApiResponses({ @ApiResponse(responseCode = "204", description = "Eliminado"),
            @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
            @ApiResponse(responseCode = "401", description = "No autorizado"),
            @ApiResponse(responseCode = "403", description = "Prohibido"),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor")})
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@Parameter(description = "ID del modelo IA", required = true) @PathVariable Long id) {
        log.warn("🗑️ Eliminando modelo IA con id={}", id);
        service.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Buscar por tipo", description = "Lista modelos IA por tipo de modelo")
    @ApiResponses({ @ApiResponse(responseCode = "200", description = "OK"), @ApiResponse(responseCode = "400", description = "Tipo inválido"),
            @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
            @ApiResponse(responseCode = "401", description = "No autorizado"),
            @ApiResponse(responseCode = "403", description = "Prohibido"),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor")})
    @GetMapping("/tipo/{tipo}")
    public ResponseEntity<Page<ModeloIADTO>> buscarporTipo(
            @Parameter(description = "Tipo de modelo", example = "CLASIFICACION") @PathVariable String tipo, @Parameter(description = "Parámetros de paginación") Pageable pageable) {
        TipoModelo tipoModelo = TipoModelo.valueOf(tipo.toUpperCase());
        return ResponseEntity.ok(service.buscarPorTipo(tipoModelo, pageable));
    }


    @Operation(summary = "Listar versiones", description = "Lista versiones de un modelo por nombre")
    @ApiResponses({ @ApiResponse(responseCode = "200", description = "OK"),
            @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
            @ApiResponse(responseCode = "401", description = "No autorizado"),
            @ApiResponse(responseCode = "403", description = "Prohibido"),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor")})
    @GetMapping("/{nombre}/versiones")
    public ResponseEntity<List<ModeloIADTO>> listarVersiones(@Parameter(description = "Nombre del modelo", required = true) @PathVariable String nombre) {
        log.debug("📥 Listando versiones del modelo nombre={}", nombre);
        return ResponseEntity.ok(service.obtenerVersionesPorNombre(nombre));
    }

    @Operation(summary = "Estadísticas", description = "Obtiene estadísticas de modelos IA")
    @ApiResponses({ @ApiResponse(responseCode = "200", description = "OK"),
            @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
            @ApiResponse(responseCode = "401", description = "No autorizado"),
            @ApiResponse(responseCode = "403", description = "Prohibido"),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor")})
    @GetMapping("/estadisticas")
    public ResponseEntity<List<ModeloIAEstadisticasDTO>> estadisticas() {
        return ResponseEntity.ok(service.obtenerEstadisticas());
    }

    @Operation(summary = "Listar recientes", description = "Lista modelos IA más recientes")
    @ApiResponses({ @ApiResponse(responseCode = "200", description = "OK"),
            @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
            @ApiResponse(responseCode = "401", description = "No autorizado"),
            @ApiResponse(responseCode = "403", description = "Prohibido"),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor")})
    @GetMapping("/recientes")
    public ResponseEntity<Page<ModeloIADTO>> listarRecientes(@Parameter(description = "Parámetros de paginación") Pageable pageable) {
        log.debug("📥 Listando modelos IA más recientes");
        return ResponseEntity.ok(service.listarRecientes(pageable));
    }
}