package org.example.apprrhh.anticipoSueldo.adapters.in;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.apprrhh.anticipoSueldo.application.AnticipoSueldoService;
import org.example.apprrhh.anticipoSueldo.application.dto.AnticipoSueldoDTO;
import org.example.apprrhh.anticipoSueldo.application.dto.AnticipoSueldoRequest;
import org.example.apprrhh.anticipoSueldo.domain.EstadoAnticipo;
import org.springframework.core.io.InputStreamResource;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.time.LocalDate;

@RestController
@RequestMapping("/api/anticipo-sueldo")
@RequiredArgsConstructor
@PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
public class AnticipoSueldoController {

    private final AnticipoSueldoService service;

    @Operation(summary = "Crear anticipo de sueldo", description = "Crea un nuevo anticipo de sueldo.",
            security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Anticipo creado", content = @Content(schema = @Schema(implementation = AnticipoSueldoDTO.class))),
        @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "404", description = "No encontrado"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @PostMapping
    public ResponseEntity<AnticipoSueldoDTO> crear(@Valid @RequestBody AnticipoSueldoRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.crear(request));
    }

    @Operation(summary = "Actualizar estado de anticipo", description = "Actualiza el estado de un anticipo de sueldo.",
            security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Estado actualizado", content = @Content(schema = @Schema(implementation = AnticipoSueldoDTO.class))),
        @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "404", description = "No encontrado"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @PutMapping("/{id}/estado")
    public ResponseEntity<AnticipoSueldoDTO> actualizarEstado(@PathVariable Long id,
                                                              @RequestParam EstadoAnticipo estado) {
        return ResponseEntity.ok(service.actualizarEstado(id, estado));
    }

    @Operation(summary = "Actualizar anticipo de sueldo", description = "Actualiza un anticipo de sueldo existente.",
            security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Anticipo actualizado", content = @Content(schema = @Schema(implementation = AnticipoSueldoDTO.class))),
        @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "404", description = "No encontrado"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @PutMapping("/{id}")
    public ResponseEntity<AnticipoSueldoDTO> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody AnticipoSueldoRequest request) {
        return ResponseEntity.ok(service.actualizar(id, request));
    }

    @Operation(summary = "Listar anticipos de sueldo", description = "Lista todos los anticipos de sueldo paginados.",
            security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Listado paginado", content = @Content(schema = @Schema(implementation = AnticipoSueldoDTO.class))),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @GetMapping
    public ResponseEntity<Page<AnticipoSueldoDTO>> listar(Pageable pageable) {
        return ResponseEntity.ok(service.listar(pageable));
    }

    @Operation(summary = "Listar anticipos por empleado", description = "Lista anticipos de sueldo por ID de empleado.",
            security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Listado paginado", content = @Content(schema = @Schema(implementation = AnticipoSueldoDTO.class))),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "404", description = "No encontrado"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @GetMapping("/empleado/{idEmpleado}")
    public ResponseEntity<Page<AnticipoSueldoDTO>> listarPorEmpleado(@PathVariable Long idEmpleado, Pageable pageable) {
        return ResponseEntity.ok(service.listarPorEmpleado(idEmpleado, pageable));
    }

    @Operation(summary = "Listar anticipos por estado", description = "Lista anticipos de sueldo por estado.",
            security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Listado paginado", content = @Content(schema = @Schema(implementation = AnticipoSueldoDTO.class))),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "404", description = "No encontrado"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @GetMapping("/estado/{estado}")
    public ResponseEntity<Page<AnticipoSueldoDTO>> listarPorEstado(@PathVariable EstadoAnticipo estado,
                                                                   Pageable pageable) {
        return ResponseEntity.ok(service.listarPorEstado(estado, pageable));
    }

    @Operation(summary = "Listar anticipos por rango de fechas", description = "Lista anticipos de sueldo por rango de fechas.",
            security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Listado paginado", content = @Content(schema = @Schema(implementation = AnticipoSueldoDTO.class))),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "404", description = "No encontrado"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @GetMapping("/rango")
    public ResponseEntity<Page<AnticipoSueldoDTO>> listarPorRango(@RequestParam LocalDate desde,
                                                                  @RequestParam LocalDate hasta,
                                                                  Pageable pageable) {
        return ResponseEntity.ok(service.listarPorRangoFechas(desde, hasta, pageable));
    }

    @Operation(summary = "Generar reporte PDF", description = "Genera un reporte en PDF de los anticipos de sueldo.",
            security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Reporte generado", content = @Content(mediaType = "application/pdf")),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @GetMapping("/reportes/pdf")
    public ResponseEntity<Resource> generarReporte() throws IOException {
        File file = service.generarReportePDF();
        InputStreamResource resource = new InputStreamResource(new FileInputStream(file));

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=reporte-anticipos.pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(resource);
    }
}