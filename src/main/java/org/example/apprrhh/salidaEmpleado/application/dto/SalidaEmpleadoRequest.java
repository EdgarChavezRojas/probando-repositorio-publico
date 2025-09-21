package org.example.apprrhh.salidaEmpleado.application.dto;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.time.LocalTime;

public record SalidaEmpleadoRequest(@NotNull Long idEmpleado,
                                    @NotNull Long idTipoSalida,
                                    @NotNull LocalDate fecha,
                                    @NotNull LocalTime horaInicio,
                                    @NotNull LocalTime horaFin,
                                    @NotNull Long autorizadoPor) {
}
