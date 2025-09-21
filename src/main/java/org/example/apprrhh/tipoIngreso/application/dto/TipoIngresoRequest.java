package org.example.apprrhh.tipoIngreso.application.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record TipoIngresoRequest(@NotBlank
                                 @Size(max = 100)
                                 String nombre,

                                 @Size(max = 255)
                                 String descripcion,

                                 @NotNull
                                 Boolean esHoraExtra,

                                 @NotNull
                                 @DecimalMin(value = "0.1")
                                 BigDecimal factor) {
}
