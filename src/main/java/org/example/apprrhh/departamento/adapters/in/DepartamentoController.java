package org.example.apprrhh.departamento.adapters.in;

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
import org.example.apprrhh.departamento.application.DepartamentoService;
import org.example.apprrhh.departamento.application.dto.DepartamentoDTO;
import org.example.apprrhh.departamento.application.dto.DepartamentoRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/departamentos")
@RequiredArgsConstructor
@Tag(name = "Departamento", description = "Gestión de departamentos")
@SecurityRequirement(name = "bearerAuth")
@PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
public class DepartamentoController {

    private final DepartamentoService service;

    @Operation(summary = "Crear departamento", description = "Crea un nuevo departamento")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Creado"),
        @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @PostMapping
    public ResponseEntity<DepartamentoDTO> create(
            @RequestBody(description = "Datos del departamento",
                required = true,
                content = @Content(schema = @Schema(implementation = DepartamentoRequest.class)))
            @org.springframework.web.bind.annotation.RequestBody @Valid DepartamentoRequest request) {
        return ResponseEntity.status(201).body(service.create(request));
    }

    @Operation(summary = "Obtener departamento", description = "Obtiene un departamento por ID")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "OK"),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "404", description = "No encontrado"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @GetMapping("/{id}")
    public ResponseEntity<DepartamentoDTO> getById(@Parameter(description = "ID del departamento", required = true) @PathVariable Long id) {
        return ResponseEntity.ok(service.findById(id));
    }

    @Operation(summary = "Listar departamentos", description = "Lista paginada de departamentos")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "OK"),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @GetMapping
    public ResponseEntity<Page<DepartamentoDTO>> getAll(@Parameter(description = "Parámetros de paginación") Pageable pageable) {
        return ResponseEntity.ok(service.findAll(pageable));
    }

    @Operation(summary = "Actualizar departamento", description = "Actualiza un departamento existente")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Actualizado"),
        @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "404", description = "No encontrado"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @PutMapping("/{id}")
    public ResponseEntity<DepartamentoDTO> update(@Parameter(description = "ID del departamento", required = true) @PathVariable Long id, @RequestBody(description = "Datos del departamento", required = true, content = @Content(schema = @Schema(implementation = DepartamentoRequest.class))) @org.springframework.web.bind.annotation.RequestBody @Valid DepartamentoRequest request) {
        return ResponseEntity.ok(service.update(id, request));
    }

    @Operation(summary = "Activar departamento", description = "Activa un departamento inactivo.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Departamento activado"),
        @ApiResponse(responseCode = "404", description = "No encontrado"),
        @ApiResponse(responseCode = "400", description = "Solicitud inválida")
    })
    @PreAuthorize("hasRole('ADMIN')")
    @PatchMapping("/{id}/activar")
    public ResponseEntity<Void> activar(@PathVariable Long id) {
        service.activar(id);
        return ResponseEntity.ok().build();
    }


    @Operation(summary = "Eliminar departamento", description = "Elimina lógicamente un departamento (lo marca como inactivo).")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Departamento eliminado lógicamente"),
        @ApiResponse(responseCode = "404", description = "No encontrado"),
        @ApiResponse(responseCode = "400", description = "Solicitud inválida")
    })
    @PreAuthorize("hasRole('ADMIN')")
    @PatchMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.ok().build();
    }

    @Operation(summary = "Asignar jefe", description = "Asigna o cambia el jefe de un departamento.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Jefe asignado"),
        @ApiResponse(responseCode = "404", description = "No encontrado"),
        @ApiResponse(responseCode = "400", description = "Solicitud inválida")
    })
    @PatchMapping("/{id}/jefe/{idJefe}")
    public ResponseEntity<Void> asignarJefe(@PathVariable Long id, @PathVariable Long idJefe) {
        service.asignarJefe(id, idJefe);
        return ResponseEntity.ok().build();
    }

    @Operation(summary = "Buscar por nombre", description = "Busca departamentos por nombre")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "OK"),
        @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @GetMapping("/buscar")
    public ResponseEntity<List<DepartamentoDTO>> buscarPorNombre(
            @Parameter(description = "Nombre a buscar", required = true) @RequestParam String nombre) {
        return ResponseEntity.ok(service.findByName(nombre));
    }
}