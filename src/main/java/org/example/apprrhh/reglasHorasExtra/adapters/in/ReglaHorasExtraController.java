package org.example.apprrhh.reglasHorasExtra.adapters.in;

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
import org.example.apprrhh.reglasHorasExtra.application.ReglaHorasExtraService;
import org.example.apprrhh.reglasHorasExtra.application.dto.CalculoHorasExtraDTO;
import org.example.apprrhh.reglasHorasExtra.application.dto.CalculoRequest;
import org.example.apprrhh.reglasHorasExtra.application.dto.ReglaHorasExtraDTO;
import org.example.apprrhh.reglasHorasExtra.application.dto.ReglaHorasExtraRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/api/reglas-horas-extra")
@RequiredArgsConstructor
@Tag(name = "ReglasHorasExtra", description = "Gestión de reglas para horas extra")
@SecurityRequirement(name = "bearerAuth")
@PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
public class ReglaHorasExtraController {
    private final ReglaHorasExtraService reglaService;


    @Operation(summary = "Listar reglas", description = "Lista paginada de reglas de horas extra")
    @ApiResponses({ @ApiResponse(responseCode = "200", description = "OK"),
            @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
            @ApiResponse(responseCode = "401", description = "No autorizado"),
            @ApiResponse(responseCode = "403", description = "Prohibido"),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor")})
    @GetMapping
    public ResponseEntity<Page<ReglaHorasExtraDTO>> getAll(
            @Parameter(description = "Parámetros de paginación") Pageable pageable) {

        return ResponseEntity.ok(reglaService.findAll(pageable));
    }

    @Operation(summary = "Obtener regla por ID", description = "Obtiene una regla por su ID")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "OK"),
        @ApiResponse(responseCode = "404", description = "No encontrada"),
            @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
            @ApiResponse(responseCode = "401", description = "No autorizado"),
            @ApiResponse(responseCode = "403", description = "Prohibido"),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @GetMapping("/{id}")
    public ResponseEntity<ReglaHorasExtraDTO> getById(
            @Parameter(description = "Identificador de la regla", required = true, example = "1")
            @PathVariable Long id) {
        return reglaService.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @Operation(summary = "Crear regla", description = "Crea una nueva regla de horas extra")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Creada"),
        @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
            @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
            @ApiResponse(responseCode = "401", description = "No autorizado"),
            @ApiResponse(responseCode = "403", description = "Prohibido"),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @PostMapping
    public ResponseEntity<ReglaHorasExtraDTO> create(
            @RequestBody(description = "Datos de la regla a crear",
                required = true,
                content = @Content(schema = @Schema(implementation = ReglaHorasExtraRequest.class)))
            @org.springframework.web.bind.annotation.RequestBody @Valid ReglaHorasExtraRequest request) {
        ReglaHorasExtraDTO nuevaRegla = reglaService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(nuevaRegla);
    }

    @Operation(summary = "Actualizar regla", description = "Actualiza una regla existente")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Actualizada"),
        @ApiResponse(responseCode = "404", description = "No encontrada"),
            @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
            @ApiResponse(responseCode = "401", description = "No autorizado"),
            @ApiResponse(responseCode = "403", description = "Prohibido"),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @PutMapping("/{id}")
    public ResponseEntity<ReglaHorasExtraDTO> update(
            @Parameter(description = "ID de la regla a actualizar", required = true)
            @PathVariable Long id,
            @RequestBody(description = "Datos de la regla a actualizar",
                required = true,
                content = @Content(schema = @Schema(implementation = ReglaHorasExtraRequest.class)))
            @org.springframework.web.bind.annotation.RequestBody @Valid ReglaHorasExtraRequest request) {
        return reglaService.update(id, request)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @Operation(summary = "Eliminar regla", description = "Elimina una regla por ID")
    @ApiResponses({ @ApiResponse(responseCode = "204", description = "Eliminada") ,
            @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
            @ApiResponse(responseCode = "401", description = "No autorizado"),
            @ApiResponse(responseCode = "403", description = "Prohibido"),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor")})
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @Parameter(description = "ID de la regla a eliminar", required = true)
            @PathVariable Long id) {
        reglaService.deleteById(id);
        return ResponseEntity.noContent().build();
    }


    @Operation(summary = "Obtener por tipo de día", description = "Devuelve la regla por tipo de día (ej. LABORAL, FESTIVO)")
    @ApiResponses({ @ApiResponse(responseCode = "200", description = "OK"), @ApiResponse(responseCode = "404", description = "No encontrada"),
            @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
            @ApiResponse(responseCode = "401", description = "No autorizado"),
            @ApiResponse(responseCode = "403", description = "Prohibido"),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor")})
    @GetMapping("/tipo/{diaTipo}")
    public ResponseEntity<ReglaHorasExtraDTO> getByDiaTipo(
            @Parameter(description = "Tipo de día", example = "LABORAL")
            @PathVariable String diaTipo) {
        ReglaHorasExtraDTO regla = reglaService.findByDiaTipo(diaTipo);
        return ResponseEntity.ok(regla);
    }

    @Operation(summary = "Calcular pago de horas extra", description = "Calcula el pago de horas extra según la regla vigente")
    @ApiResponses({ @ApiResponse(responseCode = "200", description = "OK"), @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
            @ApiResponse(responseCode = "401", description = "No autorizado"),
            @ApiResponse(responseCode = "403", description = "Prohibido"),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor")})
    @PostMapping("/calcular")
    public ResponseEntity<CalculoHorasExtraDTO> calcularPago(
            @RequestBody(description = "Datos para el cálculo de horas extra",
                required = true,
                content = @Content(schema = @Schema(implementation = CalculoRequest.class)))
            @org.springframework.web.bind.annotation.RequestBody @Valid CalculoRequest request) {
        CalculoHorasExtraDTO resultado = reglaService.calcularPago(request);
        return ResponseEntity.ok(resultado);
    }
}