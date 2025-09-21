package org.example.apprrhh.dependiente.application.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record DependienteRequest(@NotNull(message = "El ID del empleado es obligatorio") Long idEmpleado,
                                 @NotNull(message = "El tipo de dependiente es obligatorio") Long idTipoDep,
                                 @NotBlank(message = "El nombre no puede estar vacío") @Size(max = 150) String nombre,
                                 @NotNull(message = "La fecha de nacimiento es obligatoria") @Past LocalDate fechaNacimiento,
                                 @Size(max = 50) String nroDoc,
                                 @NotNull Boolean esBeneficiario) {
}
