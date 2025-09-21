package org.example.apprrhh.Deduccion.adapters.in;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.apprrhh.Deduccion.application.DeduccionService;
import org.example.apprrhh.Deduccion.application.dto.DeduccionDTO;
import org.example.apprrhh.Deduccion.application.dto.DeduccionRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/deducciones")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
public class DeduccionController {
    private final DeduccionService deduccionService;

    @GetMapping
    public ResponseEntity<Page<DeduccionDTO>> getAll(Pageable pageable) {

        return ResponseEntity.ok(deduccionService.findAll(pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<DeduccionDTO> getById(@PathVariable Long id) {
        return deduccionService.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<DeduccionDTO> create(@Valid @RequestBody DeduccionRequest request) {
        DeduccionDTO nuevaDeduccion = deduccionService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(nuevaDeduccion);
    }

    @PutMapping("/{id}")
    public ResponseEntity<DeduccionDTO> update(
            @PathVariable Long id,
            @Valid @RequestBody DeduccionRequest request) {
        return deduccionService.update(id, request)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        deduccionService.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}