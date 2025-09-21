package org.example.apprrhh.pagoPersonal.application.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PagoPersonalRequest(@NotNull Long idEmpleado,
                                  Long idNomina,

                                  @NotBlank String metodoPago,

                                  @NotNull @DecimalMin(value = "0.0", inclusive = false) BigDecimal monto,

                                  @NotNull LocalDateTime fechaPago,

                                  @Size(max = 100) String referencia,

                                  @NotBlank String estado) {
}
