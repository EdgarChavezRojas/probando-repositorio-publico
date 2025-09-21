package org.example.apprrhh.egresoEmpleado.application.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
public record EgresoEmpleadoRequest(@NotNull Long idEmpleado,
                                    @NotNull Long idTipoEgreso,
                                    @NotBlank String periodo,
                                    @Positive BigDecimal monto,
                                    String motivo,
                                    @NotBlank String estado) {
}
