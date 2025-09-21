package org.example.apprrhh.empleadoGrupo.application.dto;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record EmpleadoGrupoRequest(@NotNull Long idEmpleado,
                                   @NotNull Long idGrupo,
                                   @NotNull LocalDate vigenteDesde,
                                   LocalDate vigenteHasta) {
}
