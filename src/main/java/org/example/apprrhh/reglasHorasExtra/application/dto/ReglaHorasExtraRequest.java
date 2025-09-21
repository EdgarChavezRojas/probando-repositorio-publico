package org.example.apprrhh.reglasHorasExtra.application.dto;

import jakarta.validation.constraints.*;

public record ReglaHorasExtraRequest(@NotBlank @Size(min = 3, max = 20) String diaTipo,
                                     @NotNull @Min(0) Integer umbralMin,
                                     @NotNull @DecimalMin("1.0") Double factor,
                                     @NotNull @Min(1) Integer maxMinDiario) {
}
