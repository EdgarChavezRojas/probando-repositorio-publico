package org.example.apprrhh.pagoPersonal.application.dto;

import java.math.BigDecimal;

public record ConsolidadoPagoEmpleadoDTO(Long idEmpleado,
                                         Long cantidadPagos,
                                         BigDecimal totalPagado,
                                         BigDecimal promedioPago) {
}
