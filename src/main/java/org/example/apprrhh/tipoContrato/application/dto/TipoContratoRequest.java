package org.example.apprrhh.tipoContrato.application.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

public record TipoContratoRequest(@NotBlank String nombre,
                                  @NotBlank String descripcion,
                                  @NotBlank String regimen,
                                  @NotNull @PositiveOrZero Integer duracionMeses) {
}
