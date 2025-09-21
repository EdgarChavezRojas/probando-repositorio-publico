package org.example.apprrhh.recomendacionCurso.application.dto;

import jakarta.validation.constraints.*;

import java.time.LocalDate;

public record RecomendacionCursoRequest(@NotNull Long idEmpleado,
                                        @NotNull Long idCurso,
                                        @NotNull Long idModelo,
                                        @NotNull @DecimalMin("0.0") @DecimalMax("1.0") Double score,
                                        @NotNull LocalDate fecha) {
}
