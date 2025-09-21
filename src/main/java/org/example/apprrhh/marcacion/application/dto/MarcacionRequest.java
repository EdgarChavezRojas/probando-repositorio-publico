package org.example.apprrhh.marcacion.application.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import java.time.LocalDate;
import java.time.LocalTime;

public record MarcacionRequest(@NotNull Long idEmpleado,
                               @NotNull LocalDate fecha,
                               @NotNull LocalTime hora,
                               @NotNull @Pattern(regexp = "ENTRADA|SALIDA", message = "Tipo debe ser ENTRADA o SALIDA")
                                String tipo,
                               @NotNull @Pattern(regexp = "RELOJ|APP|WEB", message = "Origen debe ser RELOJ, APP o WEB")
                                String origen) {
}
