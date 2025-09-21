package org.example.apprrhh.reglasHorasExtra.application.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record CalculoRequest(@NotNull @Min(0) Integer minutosTrabajados,
                             @NotBlank String diaTipo,
                             @NotNull @Positive Double salarioHora) {
}
