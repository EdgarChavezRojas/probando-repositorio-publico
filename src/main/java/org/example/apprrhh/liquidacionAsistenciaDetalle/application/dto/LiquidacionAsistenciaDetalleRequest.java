package org.example.apprrhh.liquidacionAsistenciaDetalle.application.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

public record LiquidacionAsistenciaDetalleRequest(@NotNull Long idLiquidacionAsistencia,
                                                  @NotNull Long idEmpleado,
                                                  @PositiveOrZero Integer tardanzaMin,
                                                  @PositiveOrZero Double descuentoMonto,
                                                  @PositiveOrZero Integer extraMin,
                                                  @PositiveOrZero Double extraMonto,
                                                  @PositiveOrZero Integer toleranciaAplicada) {
}
