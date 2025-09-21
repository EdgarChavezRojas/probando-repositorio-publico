package org.example.apprrhh.empleado.application.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record EmpleadoRequest(@NotNull Long idSucursal,
                              @NotNull Long idDepartamento,
                              @NotNull Long idPuesto,
                              @NotBlank String nroDoc,
                              @NotBlank String tipoDoc,
                              LocalDate fechaNac,
                              String genero,
                              @NotNull LocalDate fechaIngreso) {
}
