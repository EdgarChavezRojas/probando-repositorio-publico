package org.example.apprrhh.empleadoBeneficio.application.dto;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record EmpleadoBeneficioRequest(@NotNull Long idEmpleado,
                                       @NotNull Long idBeneficio,
                                       @NotNull LocalDate fechaInicio,
                                       LocalDate fechaFin) {
}
