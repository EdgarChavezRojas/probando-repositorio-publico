package org.example.apprrhh.beneficio.application.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record BeneficioRequest(@NotBlank @Size(min = 3, max = 100) String nombre,
                               @NotBlank @Size(min = 10, max = 255) String descripcion,
                               @NotBlank @Size(min = 3, max = 50) String tipo) {
}
