package org.example.apprrhh.LogSistema.adapters.in;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.example.apprrhh.LogSistema.application.LogSistemaService;
import org.example.apprrhh.LogSistema.application.dto.LogSistemaDTO;
import org.example.apprrhh.LogSistema.application.dto.LogSistemaRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/log-sistema")
@RequiredArgsConstructor
@Tag(name = "LogSistema", description = "Logs del sistema (solo ADMIN)")
@SecurityRequirement(name = "bearerAuth")
@PreAuthorize("hasRole('ADMIN')")
public class LogSistemaController {

    private final LogSistemaService service;

    @Operation(summary = "Crear log")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Creado")
    })
    @PostMapping
    public ResponseEntity<LogSistemaDTO> crear(
            @RequestBody(description = "Datos del log a crear", required = true,
                    content = @Content(schema = @Schema(implementation = LogSistemaRequest.class)))
            @org.springframework.web.bind.annotation.RequestBody LogSistemaRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.crear(request));
    }

    @Operation(summary = "Obtener log por ID")
    @GetMapping("/{id}")
    public ResponseEntity<LogSistemaDTO> obtener(@PathVariable Long id) {
        return ResponseEntity.ok(service.obtener(id));
    }

    @Operation(summary = "Eliminar log por ID")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        service.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Buscar/Lista de logs", description = "Filtra por fechas, módulo y nivel")
    @GetMapping
    public ResponseEntity<Page<LogSistemaDTO>> buscar(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime desde,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime hasta,
            @RequestParam(required = false) String modulo,
            @RequestParam(required = false) String nivel,
            Pageable pageable
    ) {
        // Si no hay filtros, usar listar() que es más eficiente y evita problemas con NULLs en la consulta JPQL
        boolean tieneFiltros = desde != null || hasta != null || 
                               (modulo != null && !modulo.isBlank()) || 
                               (nivel != null && !nivel.isBlank());
        
        if (!tieneFiltros) {
            return ResponseEntity.ok(service.listar(pageable));
        }
        
        // Si hay filtros, usar buscar() con los parámetros
        return ResponseEntity.ok(service.buscar(desde, hasta, modulo, nivel, pageable));
    }
}

