package org.example.apprrhh.evaluacionDesempeno.application.dto;

import jakarta.validation.constraints.*;

public record EvaluacionDesempenoRequest(@NotNull Long idEmpleado,
                                         @NotBlank String periodo,
                                         @NotNull @PositiveOrZero Double puntajeTotal,
                                         @Size(max = 500) String comentarios) {
}
