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
import org.example.apprrhh.nomina.application.dto.NominaDTO;
import org.example.apprrhh.nomina.application.dto.NominaRequest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/nomina")
@RequiredArgsConstructor
@Tag(name = "Nóminas", description = "Gestión de nóminas")
@SecurityRequirement(name = "bearerAuth")
public class NominaController {

    private final NominaService service;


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
}