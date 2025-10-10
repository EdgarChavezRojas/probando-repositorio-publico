package org.example.apprrhh.beneficio.adapters.in;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.apprrhh.beneficio.application.BeneficioService;
import org.example.apprrhh.beneficio.application.dto.BeneficioDTO;
import org.example.apprrhh.beneficio.application.dto.BeneficioRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/beneficios")
@RequiredArgsConstructor
@PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
public class BeneficioController {
    private final BeneficioService beneficioService;

    @Operation(summary = "Listar todos los beneficios", description = "Obtiene todos los beneficios paginados.",
            security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Listado de beneficios", content = @Content(schema = @Schema(implementation = BeneficioDTO.class))),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @GetMapping
    public ResponseEntity<List<BeneficioDTO>> getAll(Pageable pageable) {
        List<BeneficioDTO> beneficios = beneficioService.findAll(pageable);
        return ResponseEntity.ok(beneficios);
    }

    @Operation(summary = "Obtener beneficio por ID", description = "Obtiene un beneficio por su ID.",
            security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Beneficio encontrado", content = @Content(schema = @Schema(implementation = BeneficioDTO.class))),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "404", description = "No encontrado"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @GetMapping("/{id}")
    public ResponseEntity<BeneficioDTO> getById(@PathVariable Long id) {
        return beneficioService.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @Operation(summary = "Buscar beneficios por nombre", description = "Busca beneficios por nombre.",
            security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Listado de beneficios", content = @Content(schema = @Schema(implementation = BeneficioDTO.class))),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "404", description = "No encontrado"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @GetMapping("/buscar/{nombre}")
    public ResponseEntity<Page<BeneficioDTO>> getByNombre(@PathVariable String nombre, Pageable pageable) {
        Page<BeneficioDTO> beneficios = beneficioService.searchByNombre(nombre, pageable);
        return ResponseEntity.ok(beneficios);
    }

    @Operation(summary = "Buscar beneficios por tipo", description = "Busca beneficios por tipo.",
            security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Listado de beneficios", content = @Content(schema = @Schema(implementation = BeneficioDTO.class))),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "404", description = "No encontrado"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @GetMapping("/tipo/{tipo}")
    public ResponseEntity<Page<BeneficioDTO>> getByTipos(@PathVariable String tipo, Pageable pageable) {
        Page<BeneficioDTO> beneficios = beneficioService.searchByTipo(tipo, pageable);
        return ResponseEntity.ok(beneficios);
    }

    @Operation(summary = "Crear beneficio", description = "Crea un nuevo beneficio.",
            security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Beneficio creado", content = @Content(schema = @Schema(implementation = BeneficioDTO.class))),
        @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @PostMapping
    public ResponseEntity<BeneficioDTO> create(@Valid @RequestBody BeneficioRequest request) {
        BeneficioDTO nuevoBeneficio = beneficioService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(nuevoBeneficio);
    }

    @Operation(summary = "Actualizar beneficio", description = "Actualiza un beneficio existente.",
            security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Beneficio actualizado", content = @Content(schema = @Schema(implementation = BeneficioDTO.class))),
        @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "404", description = "No encontrado"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @PutMapping("/{id}")
    public ResponseEntity<BeneficioDTO> update(
            @PathVariable Long id,
            @Valid @RequestBody BeneficioRequest request) {
        return beneficioService.update(id, request)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @Operation(summary = "Eliminar beneficio", description = "Elimina un beneficio por su ID.",
            security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Beneficio eliminado"),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "404", description = "No encontrado"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        beneficioService.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}