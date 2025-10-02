package org.example.apprrhh.jobDescription.adapters.in;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.example.apprrhh.jobDescription.application.JobDescriptionService;
import org.example.apprrhh.jobDescription.application.dto.JobDescriptionDTO;
import org.example.apprrhh.jobDescription.application.dto.JobDescriptionRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/job-description")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Job Description", description = "Operaciones relacionadas con la gestión de descripciones de puesto")
@PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
public class JobDescriptionController {

    private final JobDescriptionService service;

    @Operation(summary = "Crear descripción de puesto", description = "Crea una nueva descripción de puesto")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "OK"),
        @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @PostMapping
    public ResponseEntity<JobDescriptionDTO> crear(@RequestBody JobDescriptionRequest request,
                                                  @RequestParam(required = false) String modelo) {
        return ResponseEntity.ok(service.crear(request, modelo));
    }

    @Operation(summary = "Obtener descripción de puesto", description = "Obtiene una descripción de puesto por ID")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "OK"),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "404", description = "No encontrado"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @GetMapping("/{id}")
    public ResponseEntity<JobDescriptionDTO> obtener(@PathVariable Long id) {
        return ResponseEntity.ok(service.obtener(id));
    }

    @Operation(summary = "Listar descripciones por vacante", description = "Lista todas las descripciones de puesto asociadas a una vacante")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "OK"),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "404", description = "No encontrado"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @GetMapping("/vacante/{idVacante}")
    public ResponseEntity<List<JobDescriptionDTO>> listarPorVacante(@PathVariable Long idVacante) {
        return ResponseEntity.ok(service.listarPorVacante(idVacante));
    }

    @Operation(summary = "Actualizar descripción de puesto", description = "Actualiza una descripción de puesto existente")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Actualizado"),
        @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "404", description = "No encontrado"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @PutMapping("/{id}")
    public ResponseEntity<JobDescriptionDTO> actualizar(@PathVariable Long id,
                                                       @RequestBody JobDescriptionRequest request,
                                                       @RequestParam(required = false) String modelo) {
        return ResponseEntity.ok(service.actualizar(id, request, modelo));
    }

    @Operation(summary = "Eliminar descripción de puesto", description = "Elimina una descripción de puesto por ID")
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Eliminado"),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "404", description = "No encontrado"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        service.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Listar descripciones paginadas", description = "Lista paginada de descripciones de puesto")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "OK"),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @GetMapping("/page")
    public ResponseEntity<?> listarPaginado(Pageable
                                            pageable) {
        return ResponseEntity.ok(service.listarPaginado(pageable));
    }

    @Operation(summary = "Buscar descripciones por fechas", description = "Busca descripciones de puesto entre dos fechas")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "OK"),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @GetMapping("/fechas")
    public ResponseEntity<?> buscarPorFechas(@RequestParam("desde") java.time.LocalDate desde,
                                             @RequestParam("hasta") java.time.LocalDate hasta,
                                             Pageable pageable) {
        return ResponseEntity.ok(service.buscarPorFechas(desde, hasta, pageable));
    }



}