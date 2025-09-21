package org.example.apprrhh.okr.application.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record OKRRequest(
        @NotNull Long idEvaluacion,
        @NotBlank @Size(max = 255) String objetivo,
        @NotBlank @Size(max = 255) String kpi,
        @NotNull Double meta,
        Double resultado,
        @Size(max = 500) String comentario
) {}