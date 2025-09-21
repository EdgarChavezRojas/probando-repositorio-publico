package org.example.apprrhh.vacante.application.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record VacanteRequest(@NotNull Long idDepartamento,
                             @NotNull Long idPuesto,
                             @NotBlank @Size(max = 150) String titulo,
                             @Size(max = 500) String descripcion,
                             @NotBlank String estado) {
}
