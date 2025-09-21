package org.example.apprrhh.pasoFlujo.application.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record PasoFlujoRequest(@NotNull Long idFlujo,
                               @NotNull @Min(1) Integer orden,
                               @NotBlank String rolAprobador) {
}
