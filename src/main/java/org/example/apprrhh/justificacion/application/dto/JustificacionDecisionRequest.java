package org.example.apprrhh.justificacion.application.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record JustificacionDecisionRequest(@NotNull Long aprobadoPor,
                                           @NotBlank String estado) {
}
