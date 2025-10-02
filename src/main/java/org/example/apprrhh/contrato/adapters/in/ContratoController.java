package org.example.apprrhh.contrato.adapters.in;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.apprrhh.contrato.application.ContratoService;
import org.example.apprrhh.contrato.application.dto.ContratoDTO;
import org.example.apprrhh.contrato.application.dto.ContratoRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/contrato")
@RequiredArgsConstructor
@PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
public class ContratoController {

    private final ContratoService service;

    @Operation(summary = "Crear contrato", description = "Crea un nuevo contrato.", security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Contrato creado", content = @Content(schema = @Schema(implementation = ContratoDTO.class))),
        @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @PostMapping
    public ContratoDTO crear(@Valid @RequestBody ContratoRequest request) {
        return service.create(request);
    }

    @Operation(summary = "Obtener contrato por ID", description = "Obtiene un contrato por su ID.", security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Contrato encontrado", content = @Content(schema = @Schema(implementation = ContratoDTO.class))),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "404", description = "No encontrado"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @GetMapping("/{id}")
    public ContratoDTO obtener(@PathVariable Long id) {
        return service.get(id);
    }

    @Operation(summary = "Listar contratos", description = "Lista todos los contratos paginados.", security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Listado paginado", content = @Content(schema = @Schema(implementation = ContratoDTO.class))),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @GetMapping
    public Page<ContratoDTO> listar(Pageable pageable) {
        return service.list(pageable);
    }

    @Operation(summary = "Actualizar contrato", description = "Actualiza un contrato existente.", security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Contrato actualizado", content = @Content(schema = @Schema(implementation = ContratoDTO.class))),
        @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "404", description = "No encontrado"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @PutMapping("/{id}")
    public ContratoDTO actualizar(@PathVariable Long id, @Valid @RequestBody ContratoRequest request) {
        return service.update(id, request);
    }

    @Operation(summary = "Eliminar contrato", description = "Elimina un contrato por su ID.", security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Eliminado correctamente"),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "404", description = "No encontrado"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @DeleteMapping("/{id}")
    public void eliminar(@PathVariable Long id) {
        service.delete(id);
    }

    @Operation(summary = "Finalizar contrato", description = "Finaliza un contrato existente.", security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Contrato finalizado", content = @Content(schema = @Schema(implementation = ContratoDTO.class))),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "404", description = "No encontrado"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @PostMapping("/{id}/finalizar")
    public ContratoDTO finalizar(@PathVariable Long id) {
        return service.finalizar(id);
    }

    @Operation(summary = "Renovar contrato", description = "Renueva un contrato existente.", security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Contrato renovado", content = @Content(schema = @Schema(implementation = ContratoDTO.class))),
        @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "404", description = "No encontrado"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @PostMapping("/{id}/renovar")
    public ContratoDTO renovar(@PathVariable Long id, @Valid @RequestBody ContratoRequest request) {
        return service.renovar(id, request);
    }

    @Operation(summary = "Buscar contratos por nombre", description = "Busca contratos por nombre.", security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Listado paginado", content = @Content(schema = @Schema(implementation = ContratoDTO.class))),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @GetMapping("/search")
    public Page<ContratoDTO> buscarPorNombre(@RequestParam String nombre, Pageable pageable) {
        return service.buscarPorNombre(nombre, pageable);
    }

    @Operation(summary = "Historial de contratos por empleado", description = "Obtiene el historial de contratos de un empleado.", security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Historial encontrado", content = @Content(schema = @Schema(implementation = ContratoDTO.class))),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "404", description = "No encontrado"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @GetMapping("/empleado/{empleadoId}")
    public Page<ContratoDTO> historialPorEmpleado(@PathVariable Long empleadoId, Pageable pageable) {
        return service.historialPorEmpleado(empleadoId, pageable);
    }

    @Operation(summary = "Contratos vigentes", description = "Lista los contratos vigentes.", security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Listado de contratos vigentes", content = @Content(schema = @Schema(implementation = ContratoDTO.class))),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @GetMapping("/vigentes")
    public Page<ContratoDTO> vigentes(Pageable pageable) {
        return service.vigentes(pageable);
    }

    @Operation(summary = "Contratos por vencer", description = "Lista los contratos que están por vencer.", security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Listado de contratos por vencer", content = @Content(schema = @Schema(implementation = ContratoDTO.class))),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @GetMapping("/por-vencer")
    public Page<ContratoDTO> porVencer(@RequestParam(defaultValue = "30") int dias, Pageable pageable) {
        return service.porVencer(dias,pageable);
    }
}