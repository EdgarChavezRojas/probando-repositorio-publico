package org.example.apprrhh.liquidacionAsistenciaDetalle.application.dto;

import java.math.BigDecimal;

public record ConsolidadoEmpleadoDTO(Long idEmpleado,
                                     Long tardanzaTotal,
                                     Long extraTotal,
                                     BigDecimal descuentoTotal,
                                     BigDecimal extraMontoTotal) {
}
