package org.example.apprrhh.jobDescription.application.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record JobDescriptionRequest(@NotNull Long idVacante,
                                    @NotBlank String texto) {
}
