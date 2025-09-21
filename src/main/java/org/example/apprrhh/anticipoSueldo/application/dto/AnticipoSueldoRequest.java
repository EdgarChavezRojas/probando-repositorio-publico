package org.example.apprrhh.anticipoSueldo.application.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record AnticipoSueldoRequest(@NotNull Long idEmpleado,
                                    @NotNull @Positive BigDecimal monto,
                                    String observacion) {
}
