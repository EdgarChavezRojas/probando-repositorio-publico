package org.example.apprrhh.calendarioLaboral.adapters.in;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.apprrhh.calendarioLaboral.application.CalendarioLaboralService;
import org.example.apprrhh.calendarioLaboral.application.dto.CalendarioLaboralDTO;
import org.example.apprrhh.calendarioLaboral.application.dto.CalendarioLaboralRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@Tag(name = "Calendario Laboral", description = "Operaciones relacionadas con la gestión de calendarios laborales")
@RestController
@RequestMapping("/api/calendarios")
@RequiredArgsConstructor
@PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
public class CalendarioLaboralController {

    private final CalendarioLaboralService service;

    @Operation(summary = "Crear calendario laboral", description = "Crea un nuevo calendario laboral.", security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Calendario creado", content = @Content(schema = @Schema(implementation = CalendarioLaboralDTO.class))),
        @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @PostMapping
    public ResponseEntity<CalendarioLaboralDTO> crear(@RequestBody @Valid CalendarioLaboralRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.crear(req));
    }

    @Operation(summary = "Listar calendarios vigentes", description = "Lista todos los calendarios laborales vigentes paginados.", security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Listado paginado", content = @Content(schema = @Schema(implementation = CalendarioLaboralDTO.class))),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @GetMapping("/vigentes")
    public ResponseEntity<Page<CalendarioLaboralDTO>> listarVigentes(Pageable pageable) {
        return ResponseEntity.ok(service.listarVigentes(pageable));
    }

    @Operation(summary = "Cerrar calendario laboral", description = "Cierra un calendario laboral existente.", security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Cerrado correctamente"),
        @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "404", description = "No encontrado"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @PostMapping("/{id}/cerrar")
    public ResponseEntity<Void> cerrar(@PathVariable Long id, @RequestParam LocalDate fechaFin) {
        service.closeCalendario(id, fechaFin);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Encontrar calendarios vigentes por rango", description = "Encuentra calendarios vigentes entre dos fechas.", security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Listado paginado", content = @Content(schema = @Schema(implementation = CalendarioLaboralDTO.class))),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @GetMapping("/encontrar")
    public Page<CalendarioLaboralDTO> encontrarVigentes(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta,
            Pageable pageable) {
        return service.findVigentes(desde, hasta, pageable);
    }

    @Operation(summary = "Actualizar calendario laboral", description = "Actualiza un calendario laboral existente.", security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Calendario actualizado", content = @Content(schema = @Schema(implementation = CalendarioLaboralDTO.class))),
        @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "404", description = "No encontrado"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @PutMapping("/{id}")
    public ResponseEntity<CalendarioLaboralDTO> actualizar(@PathVariable Long id,
                                                           @RequestBody @Valid CalendarioLaboralRequest req) {
        return ResponseEntity.ok(service.update(id, req));
    }
}