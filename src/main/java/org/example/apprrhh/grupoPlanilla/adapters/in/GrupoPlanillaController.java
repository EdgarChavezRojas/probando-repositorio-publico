package org.example.apprrhh.grupoPlanilla.adapters.in;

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
import org.example.apprrhh.grupoPlanilla.application.GrupoPlanillaService;
import org.example.apprrhh.grupoPlanilla.application.dto.GrupoPlanillaDTO;
import org.example.apprrhh.grupoPlanilla.application.dto.GrupoPlanillaRequest;
import org.example.apprrhh.grupoPlanilla.domain.TipoCiclo;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/grupo-planilla")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "GrupoPlanilla", description = "Gestión de grupos de planilla")
@PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
public class GrupoPlanillaController {

    private final GrupoPlanillaService service;

    /* CRUD */
    @Operation(summary = "Crear grupo", description = "Crea un nuevo grupo de planilla")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Creado"),
        @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @PostMapping
    public GrupoPlanillaDTO crear(
            @RequestBody(description = "Datos del grupo",
                required = true,
                content = @Content(schema = @Schema(implementation = GrupoPlanillaRequest.class)))
            @org.springframework.web.bind.annotation.RequestBody @Valid GrupoPlanillaRequest request) {
        return service.crear(request);
    }

    @Operation(summary = "Actualizar grupo", description = "Actualiza un grupo de planilla")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Actualizado"),
        @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "404", description = "No encontrado"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @PutMapping("/{idGrupo}")
    public GrupoPlanillaDTO actualizar(@Parameter(description = "ID del grupo", required = true) @PathVariable Long idGrupo, @RequestBody(description = "Datos del grupo", required = true, content = @Content(schema = @Schema(implementation = GrupoPlanillaRequest.class))) @org.springframework.web.bind.annotation.RequestBody @Valid GrupoPlanillaRequest request) {
        return service.actualizar(idGrupo, request);
    }

    @Operation(summary = "Eliminar grupo", description = "Elimina un grupo por ID")
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Eliminado"),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "404", description = "No encontrado"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @DeleteMapping("/{idGrupo}")
    public void eliminar(@Parameter(description = "ID del grupo", required = true) @PathVariable Long idGrupo) {
        service.eliminar(idGrupo);
    }

    @Operation(summary = "Obtener grupo", description = "Obtiene un grupo por ID")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "OK"),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "404", description = "No encontrado"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @GetMapping("/{idGrupo}")
    public GrupoPlanillaDTO obtener(@Parameter(description = "ID del grupo", required = true) @PathVariable Long idGrupo) {
        return service.obtener(idGrupo);
    }

    @Operation(summary = "Listar grupos", description = "Lista grupos paginados")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "OK"),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @GetMapping
    public Page<GrupoPlanillaDTO> listar(@Parameter(description = "Parámetros de paginación") Pageable pageable) {
        return service.listar(pageable);
    }

    /* Búsquedas */
    @Operation(summary = "Buscar por nombre", description = "Busca grupos por nombre")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "OK"),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @GetMapping("/search")
    public Page<GrupoPlanillaDTO> buscarPorNombre(@Parameter(description = "Nombre a buscar") @RequestParam String nombre, @Parameter(description = "Parámetros de paginación") Pageable pageable) {
        return service.buscarPorNombre(nombre, pageable);
    }

    @Operation(summary = "Listar por sucursal", description = "Lista grupos por sucursal")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "OK"),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @GetMapping("/sucursal/{idSucursal}")
    public Page<GrupoPlanillaDTO> listarPorSucursal(@Parameter(description = "ID de la sucursal", required = true) @PathVariable Long idSucursal, @Parameter(description = "Parámetros de paginación") Pageable pageable) {
        return service.listarPorSucursal(idSucursal, pageable);
    }

    @Operation(summary = "Listar por ciclo", description = "Lista grupos por tipo de ciclo")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "OK"),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @GetMapping("/ciclo/{tipo}")
    public Page<GrupoPlanillaDTO> listarPorCiclo(@Parameter(description = "Tipo de ciclo", required = true) @PathVariable TipoCiclo tipo, @Parameter(description = "Parámetros de paginación") Pageable pageable) {
        return service.listarPorCiclo(tipo, pageable);
    }

    /* Miembros (N:M) */
    @Operation(summary = "Agregar empleados", description = "Agrega empleados al grupo")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Actualizado"),
        @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "404", description = "No encontrado"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @PostMapping("/{idGrupo}/empleados/agregar")
    public GrupoPlanillaDTO agregarEmpleados(@Parameter(description = "ID del grupo", required = true) @PathVariable Long idGrupo, @RequestBody(description = "IDs de empleados", required = true, content = @Content(schema = @Schema(implementation = Long.class))) @org.springframework.web.bind.annotation.RequestBody List<Long> empleadosIds) {
        return service.agregarEmpleados(idGrupo, empleadosIds);
    }

    @Operation(summary = "Quitar empleados", description = "Quita empleados del grupo")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Actualizado"),
        @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "404", description = "No encontrado"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @PostMapping("/{idGrupo}/empleados/quitar")
    public GrupoPlanillaDTO quitarEmpleados(@Parameter(description = "ID del grupo", required = true) @PathVariable Long idGrupo, @RequestBody(description = "IDs de empleados", required = true, content = @Content(schema = @Schema(implementation = Long.class))) @org.springframework.web.bind.annotation.RequestBody List<Long> empleadosIds) {
        return service.quitarEmpleados(idGrupo, empleadosIds);
    }

    @Operation(summary = "Listar empleados del grupo", description = "Lista IDs de empleados del grupo")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "OK"),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @GetMapping("/{idGrupo}/empleados")
    public List<Long> listarEmpleados(@Parameter(description = "ID del grupo", required = true) @PathVariable Long idGrupo) {
        return service.listarEmpleadosIds(idGrupo);
    }

    /* Reglas JSON */
    @Operation(summary = "Validar reglas", description = "Valida reglas JSON del grupo")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "OK"),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @GetMapping("/{idGrupo}/validar-reglas")
    public Map<String, Object> validarReglas(@Parameter(description = "ID del grupo", required = true) @PathVariable Long idGrupo) {
        return service.validarReglas(idGrupo);
    }

    @Operation(summary = "Actualizar reglas", description = "Actualiza el JSON de reglas del grupo")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Actualizado"),
        @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "404", description = "No encontrado"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @PutMapping("/{idGrupo}/reglas")
    public GrupoPlanillaDTO actualizarReglas(@Parameter(description = "ID del grupo", required = true) @PathVariable Long idGrupo, @RequestBody(description = "Reglas en formato JSON", required = true, content = @Content(schema = @Schema(implementation = String.class))) @org.springframework.web.bind.annotation.RequestBody String reglasJson) {
        return service.actualizarReglas(idGrupo, reglasJson);
    }
}