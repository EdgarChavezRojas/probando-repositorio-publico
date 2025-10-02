package org.example.apprrhh.puesto.adapters.in;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.Parameter;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.apprrhh.puesto.application.PuestoService;
import org.example.apprrhh.puesto.application.dto.PuestoDTO;
import org.example.apprrhh.puesto.application.dto.PuestoRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/puestos")
@RequiredArgsConstructor
@Tag(name = "Puestos", description = "Gestión de puestos de trabajo")
@SecurityRequirement(name = "bearerAuth")
@PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
public class PuestoController {
    private final PuestoService puestoService;

    @Operation(summary = "Listar puestos", description = "Lista paginada de puestos")
    @ApiResponses({ @ApiResponse(responseCode = "200", description = "OK") })
    @GetMapping
    public ResponseEntity<Page<PuestoDTO>> getAll(@Parameter(description = "Parámetros de paginación") Pageable pageable) {

        return ResponseEntity.ok(puestoService.findAll(pageable));
    }

    @Operation(summary = "Obtener puesto", description = "Obtiene un puesto por ID")
    @ApiResponses({ @ApiResponse(responseCode = "200", description = "OK"), @ApiResponse(responseCode = "404", description = "No encontrado") })
    @GetMapping("/{id}")
    public ResponseEntity<PuestoDTO> getById(@Parameter(description = "ID del puesto", required = true) @PathVariable Long id) {
        return puestoService.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @Operation(summary = "Crear puesto", description = "Crea un nuevo puesto")
    @ApiResponses({ @ApiResponse(responseCode = "201", description = "Creado") })
    @PostMapping
    public ResponseEntity<PuestoDTO> create(@Parameter(description = "Cuerpo del puesto") @Valid @RequestBody PuestoRequest request) {
        PuestoDTO nuevoPuesto = puestoService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(nuevoPuesto);
    }

    @Operation(summary = "Actualizar puesto", description = "Actualiza un puesto existente")
    @ApiResponses({ @ApiResponse(responseCode = "200", description = "Actualizado"), @ApiResponse(responseCode = "404", description = "No encontrado") })
    @PutMapping("/{id}")
    public ResponseEntity<PuestoDTO> update(
            @Parameter(description = "ID del puesto a actualizar", required = true) @PathVariable Long id,
            @Parameter(description = "Cuerpo del puesto") @Valid @RequestBody PuestoRequest request) {
        return puestoService.update(id, request)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @Operation(summary = "Eliminar puesto", description = "Elimina un puesto por ID")
    @ApiResponses({ @ApiResponse(responseCode = "204", description = "Eliminado") })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@Parameter(description = "ID del puesto a eliminar", required = true) @PathVariable Long id) {
        puestoService.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}