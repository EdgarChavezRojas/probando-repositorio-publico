package org.example.apprrhh.boletaPago.adapters.in;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.apprrhh.boletaPago.application.BoletaPagoService;
import org.example.apprrhh.boletaPago.application.dto.BoletaPagoDTO;
import org.example.apprrhh.boletaPago.application.dto.BoletaPagoRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/boleta-pago")
@RequiredArgsConstructor
@PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
public class BoletaPagoController {

    private final BoletaPagoService service;

    @Operation(summary = "Crear boleta de pago", description = "Crea una nueva boleta de pago.", security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponse(responseCode = "200", description = "Boleta de pago creada", content = @Content(schema = @Schema(implementation = BoletaPagoDTO.class)))
    @ApiResponse(responseCode = "400", description = "Solicitud inválida")
    @ApiResponse(responseCode = "401", description = "No autenticado")
    @ApiResponse(responseCode = "403", description = "Prohibido")
    @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    @PostMapping
    public BoletaPagoDTO crear(@Valid @RequestBody BoletaPagoRequest request) {
        return service.crear(request);
    }

    @Operation(summary = "Actualizar boleta de pago", description = "Actualiza una boleta de pago existente.", security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponse(responseCode = "200", description = "Boleta de pago actualizada", content = @Content(schema = @Schema(implementation = BoletaPagoDTO.class)))
    @ApiResponse(responseCode = "400", description = "Solicitud inválida")
    @ApiResponse(responseCode = "401", description = "No autenticado")
    @ApiResponse(responseCode = "403", description = "Prohibido")
    @ApiResponse(responseCode = "404", description = "No encontrado")
    @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    @PutMapping("/{idBoleta}")
    public BoletaPagoDTO actualizar(@PathVariable Long idBoleta, @Valid @RequestBody BoletaPagoRequest request) {
        return service.actualizar(idBoleta, request);
    }

    @Operation(summary = "Eliminar boleta de pago", description = "Elimina una boleta de pago por su ID.", security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponse(responseCode = "204", description = "Eliminado correctamente")
    @ApiResponse(responseCode = "401", description = "No autenticado")
    @ApiResponse(responseCode = "403", description = "Prohibido")
    @ApiResponse(responseCode = "404", description = "No encontrado")
    @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    @DeleteMapping("/{idBoleta}")
    public void eliminar(@PathVariable Long idBoleta) {
        service.eliminar(idBoleta);
    }

    @Operation(summary = "Obtener boleta de pago por ID", description = "Obtiene una boleta de pago por su ID.", security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponse(responseCode = "200", description = "Boleta de pago encontrada", content = @Content(schema = @Schema(implementation = BoletaPagoDTO.class)))
    @ApiResponse(responseCode = "401", description = "No autenticado")
    @ApiResponse(responseCode = "403", description = "Prohibido")
    @ApiResponse(responseCode = "404", description = "No encontrado")
    @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    @GetMapping("/{idBoleta}")
    public BoletaPagoDTO obtener(@PathVariable Long idBoleta) {
        return service.obtener(idBoleta);
    }

    @Operation(summary = "Listar boletas de pago", description = "Lista todas las boletas de pago paginadas.", security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponse(responseCode = "200", description = "Listado de boletas de pago", content = @Content(schema = @Schema(implementation = BoletaPagoDTO.class)))
    @ApiResponse(responseCode = "401", description = "No autenticado")
    @ApiResponse(responseCode = "403", description = "Prohibido")
    @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    @GetMapping
    public List<BoletaPagoDTO> listar(Pageable pageable) {
        return service.listar(pageable);
    }

    @Operation(summary = "Buscar boletas de pago por empleado", description = "Busca boletas de pago por número de documento de empleado.", security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponse(responseCode = "200", description = "Listado de boletas de pago", content = @Content(schema = @Schema(implementation = BoletaPagoDTO.class)))
    @ApiResponse(responseCode = "401", description = "No autenticado")
    @ApiResponse(responseCode = "403", description = "Prohibido")
    @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    @GetMapping("/search")
    public List<BoletaPagoDTO> buscarPorEmpleado(@RequestParam String nroDoc, Pageable pageable) {
        return service.buscarPorEmpleadoDoc(nroDoc, pageable);
    }

    @Operation(summary = "Listar boletas por nómina", description = "Obtiene todas las boletas de pago de una nómina específica.", security = @SecurityRequirement(name = "bearerAuth"))

        @ApiResponse(responseCode = "200", description = "Listado de boletas de pago", content = @Content(schema = @Schema(implementation = BoletaPagoDTO.class)))
        @ApiResponse(responseCode = "401", description = "No autenticado")
        @ApiResponse(responseCode = "403", description = "Prohibido")
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")

    @GetMapping("/nomina/{idNomina}")
    public Page<BoletaPagoDTO> listarPorNomina(@PathVariable Long idNomina, Pageable pageable) {
        return service.listarPorNomina(idNomina, pageable);
    }

    @Operation(summary = "Exportar boleta de pago en PDF", description = "Exporta la boleta de pago en formato PDF.", security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponse(responseCode = "200", description = "PDF generado correctamente", content = @Content(mediaType = "application/pdf"))
    @ApiResponse(responseCode = "404", description = "No encontrado")
    @GetMapping(value = "/{idBoleta}/pdf", produces = "application/pdf")
    public @ResponseBody byte[] exportarPDF(@PathVariable Long idBoleta) {
        return service.exportarPDF(idBoleta);
    }
}