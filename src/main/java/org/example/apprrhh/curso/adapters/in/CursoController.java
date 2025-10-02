package org.example.apprrhh.curso.adapters.in;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.apprrhh.curso.application.CursoService;
import org.example.apprrhh.curso.application.dto.CursoDTO;
import org.example.apprrhh.curso.application.dto.CursoRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Cursos", description = "Operaciones relacionadas con la gestión de cursos de capacitación")
@RestController
@RequestMapping("/api/cursos")
@RequiredArgsConstructor
@PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
public class CursoController {
    private final CursoService cursoService;

    // CRUD Básico
    @Operation(summary = "Listar cursos", description = "Obtiene todos los cursos paginados.", security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Listado de cursos", content = @Content(schema = @Schema(implementation = CursoDTO.class))),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @GetMapping
    public ResponseEntity<Page<CursoDTO>> getAll(Pageable pageable) {
        Page<CursoDTO> cursos = cursoService.findAll(pageable);
        return ResponseEntity.ok(cursos);
    }

    @Operation(summary = "Obtener curso por ID", description = "Obtiene un curso por su ID.", security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Curso encontrado", content = @Content(schema = @Schema(implementation = CursoDTO.class))),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "404", description = "No encontrado"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @GetMapping("/{id}")
    public ResponseEntity<CursoDTO> getById(@PathVariable Long id) {
        return cursoService.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @Operation(summary = "Crear curso", description = "Crea un nuevo curso.", security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Curso creado", content = @Content(schema = @Schema(implementation = CursoDTO.class))),
        @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @PostMapping
    public ResponseEntity<CursoDTO> create(@Valid @RequestBody CursoRequest request) {
        CursoDTO nuevoCurso = cursoService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(nuevoCurso);
    }

    @Operation(summary = "Actualizar curso", description = "Actualiza un curso existente.", security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Curso actualizado", content = @Content(schema = @Schema(implementation = CursoDTO.class))),
        @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "404", description = "No encontrado"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @PutMapping("/{id}")
    public ResponseEntity<CursoDTO> update(
            @PathVariable Long id,
            @Valid @RequestBody CursoRequest request) {
        return cursoService.update(id, request)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @Operation(summary = "Eliminar curso", description = "Elimina un curso por su ID.", security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Eliminado correctamente"),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "404", description = "No encontrado"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        cursoService.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    // Endpoints Adicionales
    @Operation(summary = "Listar cursos por categoría", description = "Lista cursos por categoría.", security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Listado de cursos", content = @Content(schema = @Schema(implementation = CursoDTO.class))),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @GetMapping("/categoria/{categoria}")
    public ResponseEntity<Page<CursoDTO>> getByCategoria(@PathVariable String categoria, Pageable pageable) {
        Page<CursoDTO> cursos = cursoService.findByCategoria(categoria, pageable);
        return ResponseEntity.ok(cursos);
    }

    @Operation(summary = "Listar cursos por proveedor", description = "Lista cursos por proveedor.", security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Listado de cursos", content = @Content(schema = @Schema(implementation = CursoDTO.class))),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @GetMapping("/proveedor/{proveedor}")
    public ResponseEntity<Page<CursoDTO>> getByProveedor(@PathVariable String proveedor, Pageable pageable) {
        Page<CursoDTO> cursos = cursoService.findByProveedor(proveedor, pageable);
        return ResponseEntity.ok(cursos);
    }

    @Operation(summary = "Listar cursos por duración", description = "Lista cursos por rango de duración en horas.", security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Listado de cursos", content = @Content(schema = @Schema(implementation = CursoDTO.class))),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @GetMapping("/duracion")
    public ResponseEntity<Page<CursoDTO>> getByDuracion(
            @RequestParam Integer minHoras,
            @RequestParam Integer maxHoras,
            Pageable pageable) {
        Page<CursoDTO> cursos = cursoService.findByDuracionBetween(minHoras, maxHoras, pageable);
        return ResponseEntity.ok(cursos);
    }
}