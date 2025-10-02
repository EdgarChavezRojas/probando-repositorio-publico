package org.example.apprrhh.feriado.adapters.in;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.apprrhh.feriado.application.FeriadoService;
import org.example.apprrhh.feriado.application.dto.FeriadoDTO;
import org.example.apprrhh.feriado.application.dto.FeriadoRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;


@Tag(name = "Feriados", description = "Operaciones relacionadas con la gestión de feriados")
@RestController
@RequestMapping("/api/feriados")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
public class FeriadoController {
    private final FeriadoService feriadoService;

    @Operation(summary = "Listar feriados", description = "Obtiene todos los feriados paginados")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "OK"),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @GetMapping
    public ResponseEntity<Page<FeriadoDTO>> getAll(Pageable pageable) {
        Page<FeriadoDTO> feriados = feriadoService.findAll(pageable);
        return ResponseEntity.ok(feriados);
    }

    @Operation(summary = "Obtener feriado", description = "Obtiene un feriado por ID")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "OK"),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "404", description = "No encontrado"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @GetMapping("/{id}")
    public ResponseEntity<FeriadoDTO> getById(@PathVariable Long id) {
        return feriadoService.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @Operation(summary = "Crear feriado", description = "Crea un nuevo feriado")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Creado"),
        @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @PostMapping
    public ResponseEntity<FeriadoDTO> create(@Valid @RequestBody FeriadoRequest request) {
        FeriadoDTO nuevoFeriado = feriadoService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(nuevoFeriado);
    }

    @Operation(summary = "Actualizar feriado", description = "Actualiza un feriado existente")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Actualizado"),
        @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "404", description = "No encontrado"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @PutMapping("/{id}")
    public ResponseEntity<FeriadoDTO> update(
            @PathVariable Long id,
            @Valid @RequestBody FeriadoRequest request) {
        return feriadoService.update(id, request)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @Operation(summary = "Eliminar feriado", description = "Elimina un feriado por ID")
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Eliminado"),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "404", description = "No encontrado"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        feriadoService.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Listar por país", description = "Lista feriados por país")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "OK"),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @GetMapping("/pais/{pais}")
    public ResponseEntity<Page<FeriadoDTO>> getByPais(@PathVariable String pais, Pageable pageable) {
        Page<FeriadoDTO> feriados = feriadoService.findByPais(pais, pageable);
        return ResponseEntity.ok(feriados);
    }

    @Operation(summary = "Listar por sucursal", description = "Lista feriados por sucursal")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "OK"),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @GetMapping("/sucursal/{sucursalId}")
    public ResponseEntity<Page<FeriadoDTO>> getBySucursal(@PathVariable Long sucursalId, Pageable pageable) {
        Page<FeriadoDTO> feriados = feriadoService.findBySucursalId(sucursalId, pageable);
        return ResponseEntity.ok(feriados);
    }

    @Operation(summary = "¿Es feriado?", description = "Verifica si una fecha es feriado, opcional por país/sucursal")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "OK"),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @GetMapping("/verificar")
    public ResponseEntity<Boolean> esDiaFeriado(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha,
            @RequestParam(required = false) String pais,
            @RequestParam(required = false) Long sucursalId) {

        boolean esFeriado = feriadoService.esDiaFeriado(fecha, pais, sucursalId);
        return ResponseEntity.ok(esFeriado);
    }

    @Operation(summary = "Feriados por rango", description = "Lista feriados entre dos fechas")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "OK"),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @GetMapping("/rango")
    public Page<FeriadoDTO> getFeriadosPorRango(
            @RequestParam("from") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam("to") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            Pageable pageable
    ) {
        return feriadoService.byRango(from, to, pageable);
    }
}