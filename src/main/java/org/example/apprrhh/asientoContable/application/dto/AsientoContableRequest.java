package org.example.apprrhh.asientoContable.application.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record AsientoContableRequest(@NotBlank(message = "La cuenta contable es obligatoria")
                                      String cuenta,

                                     @NotNull @PositiveOrZero
                                     BigDecimal debe,

                                     @NotNull @PositiveOrZero
                                      BigDecimal haber,

                                     @Size(max = 255)
                                      String glosa,

                                     @NotNull
                                      Long idComprobante) {
}
