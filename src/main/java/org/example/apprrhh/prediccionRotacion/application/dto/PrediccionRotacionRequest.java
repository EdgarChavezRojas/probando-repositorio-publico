package org.example.apprrhh.prediccionRotacion.application.dto;

import jakarta.validation.constraints.*;

import java.time.LocalDateTime;

public record PrediccionRotacionRequest(@NotNull Long idEmpleado,
                                        @NotNull Long idModelo,
                                        @NotNull @DecimalMin("0.0") @DecimalMax("1.0") Double probabilidad,
                                        @NotNull LocalDateTime fechaPred,
                                        @NotBlank String explicabilidadJson) {
}
