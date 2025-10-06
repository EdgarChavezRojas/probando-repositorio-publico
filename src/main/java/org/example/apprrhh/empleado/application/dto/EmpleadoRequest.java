package org.example.apprrhh.empleado.application.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record EmpleadoRequest(@NotNull Long idSucursal,
                              @NotNull Long idDepartamento,
                              @NotNull Long idPuesto,
                              @NotBlank String nroDoc,
                              @NotBlank String tipoDoc,
                              @NotBlank LocalDate fechaNac,
                              @NotBlank String genero,
                              @NotNull String numeroTelefono,
                              @NotNull LocalDate fechaIngreso) {
}
