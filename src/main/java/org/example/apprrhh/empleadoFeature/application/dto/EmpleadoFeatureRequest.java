package org.example.apprrhh.empleadoFeature.application.dto;

import jakarta.validation.constraints.*;

import java.time.LocalDateTime;

public record EmpleadoFeatureRequest(@NotNull Long idEmpleado,
                                     @NotNull Long idFeature,
                                     @NotBlank String valorJson,
                                     @NotNull LocalDateTime ts) {
}
