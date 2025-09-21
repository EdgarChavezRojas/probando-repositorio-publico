package org.example.apprrhh.liquidacionAsistenciaDetalle.application.dto;

public record LiquidacionAsistenciaDetalleDTO(Long idLiquidacionAsistenciaDetalle,
                                              Long idLiquidacionAsistencia,
                                              Long idEmpleado,
                                              Integer tardanzaMin,
                                              Double descuentoMonto,
                                              Integer extraMin,
                                              Double extraMonto,
                                              Integer toleranciaAplicada) {
}
