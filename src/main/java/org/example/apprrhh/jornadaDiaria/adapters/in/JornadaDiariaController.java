package org.example.apprrhh.jornadaDiaria.adapters.in;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.apprrhh.jornadaDiaria.application.JornadaDiariaService;
import org.example.apprrhh.jornadaDiaria.application.dto.JornadaDiariaDTO;
import org.example.apprrhh.jornadaDiaria.application.dto.JornadaDiariaRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/jornadas")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
public class JornadaDiariaController {

    private final JornadaDiariaService service;

    @Operation(summary = "Eliminar jornada", description = "Elimina una jornada por ID")
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Eliminado"),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "404", description = "No encontrado"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Obtener jornada", description = "Obtiene una jornada por ID")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "OK"),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "404", description = "No encontrado"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @GetMapping("/{id}")
    public ResponseEntity<JornadaDiariaDTO> findById(@PathVariable Long id) {
        return ResponseEntity.ok(service.findById(id));
    }

    @Operation(summary = "Listar jornadas", description = "Lista jornadas paginadas")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "OK"),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @GetMapping
    public ResponseEntity<Page<JornadaDiariaDTO>> findAll(Pageable pageable) {
        return ResponseEntity.ok(service.findAll(pageable));
    }

    @Operation(summary = "Listar por empleado y rango", description = "Lista jornadas por empleado y rango de fechas")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "OK"),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @GetMapping("/empleado/{idEmpleado}/rango")
    public ResponseEntity<Page<JornadaDiariaDTO>> findByEmpleadoAndRango(
            @PathVariable Long idEmpleado,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta,
            Pageable pageable) {
        return ResponseEntity.ok(service.findByEmpleadoAndRango(idEmpleado, desde, hasta, pageable));
    }

    @Operation(summary = "Calcular desde marcaciones", description = "Calcula la jornada a partir de marcaciones y reglas")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "OK"),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "404", description = "No encontrado"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @PostMapping("/empleado/{idEmpleado}/fecha/{fecha}/{idReglaAsistencia}/{idReglaHoraExtra}/calcular")
    public ResponseEntity<JornadaDiariaDTO> calcularDesdeMarcaciones(
            @PathVariable Long idEmpleado,
            @PathVariable Long idReglaAsistencia,
            @PathVariable Long idReglaHoraExtra,
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha) {
        return ResponseEntity.ok(service.calcularDesdeMarcaciones(idEmpleado, fecha, idReglaAsistencia, idReglaHoraExtra));
    }

    @Operation(summary = "Ajustar jornada", description = "Ajusta una jornada existente aplicando reglas")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Actualizado"),
        @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "404", description = "No encontrado"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @PutMapping("/{id}/ajustar")
    public ResponseEntity<JornadaDiariaDTO> ajustarJornada(
            @PathVariable Long id,
            @RequestParam Long idReglaAsistencia,
            @RequestParam Long idReglaHoraExtra,
            @RequestParam(required = false) String observacion) {
        JornadaDiariaDTO dto = service.ajustar(id, idReglaAsistencia, idReglaHoraExtra, observacion);
        return ResponseEntity.ok(dto);
    }
}