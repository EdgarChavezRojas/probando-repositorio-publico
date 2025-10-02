package org.example.apprrhh.boletaDeduccion.adapters.in;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.example.apprrhh.boletaDeduccion.application.BoletaDeduccionService;
import org.example.apprrhh.boletaDeduccion.application.dto.BoletaDeduccionDTO;
import org.example.apprrhh.boletaDeduccion.application.dto.BoletaDeduccionRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/boleta-deduccion")
@PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
public class BoletaDeduccionController {

    private final BoletaDeduccionService service;

    public BoletaDeduccionController(BoletaDeduccionService service) {
        this.service = service;
    }

    @Operation(summary = "Crear boleta deducción", description = "Crea una nueva boleta deducción.",
            security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Boleta deducción creada", content = @Content(schema = @Schema(implementation = BoletaDeduccionDTO.class))),
        @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @PostMapping
    public ResponseEntity<BoletaDeduccionDTO> crear(@RequestBody BoletaDeduccionRequest request) {
        return new ResponseEntity<>(service.crear(request), HttpStatus.CREATED);
    }

    @Operation(summary = "Obtener boleta deducción por ID", description = "Obtiene una boleta deducción por ID de boleta y deducción.",
            security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Boleta deducción encontrada", content = @Content(schema = @Schema(implementation = BoletaDeduccionDTO.class))),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "404", description = "No encontrado"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @GetMapping("/{idBoleta}/{idDeduccion}")
    public ResponseEntity<BoletaDeduccionDTO> obtenerPorId(@PathVariable Long idBoleta, @PathVariable Long idDeduccion) {
        return service.obtenerPorId(idBoleta, idDeduccion)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @Operation(summary = "Listar boletas deducción", description = "Lista todas las boletas deducción paginadas.",
            security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Listado de boletas deducción", content = @Content(schema = @Schema(implementation = BoletaDeduccionDTO.class))),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @GetMapping
    public List<BoletaDeduccionDTO> listar(Pageable pageable) {
        return service.listarTodos(pageable);
    }

    @Operation(summary = "Eliminar boleta deducción", description = "Elimina una boleta deducción por ID de boleta y deducción.",
            security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Eliminado correctamente"),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "404", description = "No encontrado"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @DeleteMapping("/{idBoleta}/{idDeduccion}")
    public ResponseEntity<Void> eliminar(@PathVariable Long idBoleta, @PathVariable Long idDeduccion) {
        service.eliminar(idBoleta, idDeduccion);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Actualizar boleta deducción", description = "Actualiza una boleta deducción existente.",
            security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Boleta deducción actualizada", content = @Content(schema = @Schema(implementation = BoletaDeduccionDTO.class))),
        @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "404", description = "No encontrado"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @PutMapping("/{idBoleta}/{idDeduccion}")
    public ResponseEntity<BoletaDeduccionDTO> actualizar(@PathVariable Long idBoleta, @PathVariable Long idDeduccion, @RequestBody BoletaDeduccionRequest request) {
        return ResponseEntity.ok(service.actualizar(idBoleta, idDeduccion, request));}

}
