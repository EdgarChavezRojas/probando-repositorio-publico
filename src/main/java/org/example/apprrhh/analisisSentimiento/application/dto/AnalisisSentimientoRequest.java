package org.example.apprrhh.analisisSentimiento.application.dto;

import jakarta.validation.constraints.*;
import org.example.apprrhh.analisisSentimiento.domain.OrigenSentimiento;

public record AnalisisSentimientoRequest(@Positive(message = "El ID del empleado debe ser positivo")
                                          Long idEmpleado,  // opcional, pero validamos si viene

                                         @NotNull(message = "El origen no puede ser nulo")
                                         OrigenSentimiento origen,

                                         @NotBlank(message = "El texto no puede estar vacío")
                                          @Size(min = 5, max = 1000, message = "El texto debe tener entre 5 y 1000 caracteres")
                                          String texto,

                                         @NotNull(message = "El score no puede ser nulo")
                                          @DecimalMin(value = "-1.0", inclusive = true, message = "El score debe ser >= -1.0")
                                          @DecimalMax(value = "1.0", inclusive = true, message = "El score debe ser <= 1.0")
                                          Double score) {
}
