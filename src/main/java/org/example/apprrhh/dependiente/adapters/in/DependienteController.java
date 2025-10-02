package org.example.apprrhh.dependiente.adapters.in;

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
import org.example.apprrhh.dependiente.application.DependienteService;
import org.example.apprrhh.dependiente.application.dto.DependienteDTO;
import org.example.apprrhh.dependiente.application.dto.DependienteRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/dependientes")
@RequiredArgsConstructor
@Tag(name = "Dependientes", description = "Gestión de dependientes de empleados")
@SecurityRequirement(name = "bearerAuth")
@PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
public class DependienteController {

    private final DependienteService service;

    @Operation(summary = "Crear dependiente", description = "Crea un nuevo dependiente para un empleado")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Creado"),
        @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @PostMapping
    public ResponseEntity<DependienteDTO> crear(
            @RequestBody(description = "Datos del dependiente a crear",
                required = true,
                content = @Content(schema = @Schema(implementation = DependienteRequest.class)))
            @org.springframework.web.bind.annotation.RequestBody DependienteRequest request) {
        return ResponseEntity.ok(service.crear(request));
    }

    @Operation(summary = "Obtener dependiente", description = "Obtiene un dependiente por su ID")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "OK"),
        @ApiResponse(responseCode = "404", description = "No encontrado")
    })
    @GetMapping("/{id}")
    public ResponseEntity<DependienteDTO> obtener(
            @Parameter(description = "ID del dependiente", required = true) @PathVariable Long id) {
        return ResponseEntity.ok(service.obtener(id));
    }

    @Operation(summary = "Listar dependientes", description = "Lista paginada de dependientes")
    @ApiResponses({ @ApiResponse(responseCode = "200", description = "OK") })
    @GetMapping
    public ResponseEntity<Page<DependienteDTO>> listar(
            @Parameter(description = "Parámetros de paginación")
            @PageableDefault(page = 0, size = 10, sort = "idDependiente") Pageable pageable) {
        return ResponseEntity.ok(service.listar(pageable));
    }

    @Operation(summary = "Actualizar dependiente", description = "Actualiza un dependiente existente")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Actualizado"),
        @ApiResponse(responseCode = "404", description = "No encontrado")
    })
    @PutMapping("/{id}")
    public ResponseEntity<DependienteDTO> actualizar(
            @Parameter(description = "ID del dependiente a actualizar", required = true) @PathVariable Long id,
            @RequestBody(description = "Datos del dependiente a actualizar",
                required = true,
                content = @Content(schema = @Schema(implementation = DependienteRequest.class)))
            @org.springframework.web.bind.annotation.RequestBody DependienteRequest request) {
        return ResponseEntity.ok(service.actualizar(id, request));
    }

    @Operation(summary = "Eliminar dependiente", description = "Elimina un dependiente por ID")
    @ApiResponses({ @ApiResponse(responseCode = "204", description = "Eliminado") })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(
            @Parameter(description = "ID del dependiente a eliminar", required = true) @PathVariable Long id) {
        service.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Listar por empleado", description = "Lista dependientes por ID de empleado")
    @ApiResponses({ @ApiResponse(responseCode = "200", description = "OK") })
    @GetMapping("/empleado/{idEmpleado}")
    public ResponseEntity<Page<DependienteDTO>> listarPorEmpleado(
            @Parameter(description = "ID del empleado", required = true) @PathVariable Long idEmpleado,
            @Parameter(description = "Parámetros de paginación")
            @PageableDefault(sort = "idDependiente") Pageable pageable) {
        return ResponseEntity.ok(service.listarPorEmpleado(idEmpleado, pageable));
    }

    @Operation(summary = "Listar beneficiarios", description = "Lista dependientes marcados como beneficiarios")
    @ApiResponses({ @ApiResponse(responseCode = "200", description = "OK") })
    @GetMapping("/beneficiarios")
    public ResponseEntity<Page<DependienteDTO>> listarBeneficiarios(
            @Parameter(description = "Parámetros de paginación")
            @PageableDefault(sort = "idDependiente") Pageable pageable) {
        return ResponseEntity.ok(service.listarBeneficiarios(pageable));
    }
}