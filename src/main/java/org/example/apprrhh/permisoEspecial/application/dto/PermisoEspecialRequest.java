package org.example.apprrhh.permisoEspecial.application.dto;

import jakarta.validation.constraints.*;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public record PermisoEspecialRequest(@NotNull Long idEmpleado,
                                     @NotBlank String tipo,
                                     @NotNull LocalDate desde,
                                     @NotNull LocalDate hasta,
                                     LocalTime ventanaInicio,
                                     LocalTime ventanaFin,
                                     @NotEmpty List<@Min(0) @Max(6) Integer> diasSemana,
                                     boolean goceHaberes,
                                     @NotNull Long aprobadoPor) {
}
