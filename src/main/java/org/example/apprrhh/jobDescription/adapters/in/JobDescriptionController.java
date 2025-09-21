package org.example.apprrhh.jobDescription.adapters.in;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import lombok.RequiredArgsConstructor;
import org.example.apprrhh.jobDescription.application.JobDescriptionService;
import org.example.apprrhh.jobDescription.application.dto.JobDescriptionDTO;
import org.example.apprrhh.jobDescription.application.dto.JobDescriptionRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/job-descriptions")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
public class JobDescriptionController {

    private final JobDescriptionService service;

    @PostMapping
    public ResponseEntity<JobDescriptionDTO> crear(@RequestBody JobDescriptionRequest request,
                                                  @RequestParam(required = false) String modelo) {
        return ResponseEntity.ok(service.crear(request, modelo));
    }

    @GetMapping("/{id}")
    public ResponseEntity<JobDescriptionDTO> obtener(@PathVariable Long id) {
        return ResponseEntity.ok(service.obtener(id));
    }

    @GetMapping("/vacante/{idVacante}")
    public ResponseEntity<List<JobDescriptionDTO>> listarPorVacante(@PathVariable Long idVacante) {
        return ResponseEntity.ok(service.listarPorVacante(idVacante));
    }


    @PutMapping("/{id}")
    public ResponseEntity<JobDescriptionDTO> actualizar(@PathVariable Long id,
                                                       @RequestBody JobDescriptionRequest request,
                                                       @RequestParam(required = false) String modelo) {
        return ResponseEntity.ok(service.actualizar(id, request, modelo));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        service.eliminar(id);
        return ResponseEntity.noContent().build();
    }


    @GetMapping("/page")
    public ResponseEntity<?> listarPaginado(@RequestParam(defaultValue = "0") int page,
                                            @RequestParam(defaultValue = "10") int size) {
        org.springframework.data.domain.Pageable pageable = org.springframework.data.domain.PageRequest.of(page, size);
        return ResponseEntity.ok(service.listarPaginado(pageable));
    }

    @GetMapping("/fechas")
    public ResponseEntity<?> buscarPorFechas(@RequestParam("desde") java.time.LocalDate desde,
                                             @RequestParam("hasta") java.time.LocalDate hasta,
                                             @RequestParam(defaultValue = "0") int page,
                                             @RequestParam(defaultValue = "10") int size) {
        org.springframework.data.domain.Pageable pageable = org.springframework.data.domain.PageRequest.of(page, size);
        return ResponseEntity.ok(service.buscarPorFechas(desde, hasta, pageable));
    }



}