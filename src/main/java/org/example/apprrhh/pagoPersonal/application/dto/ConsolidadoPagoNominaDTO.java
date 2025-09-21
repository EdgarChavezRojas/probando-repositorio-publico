package org.example.apprrhh.pagoPersonal.application.dto;

import java.math.BigDecimal;

public record ConsolidadoPagoNominaDTO(Long idNomina,
                                       Long cantidadPagos,
                                       BigDecimal totalPagado) {
}
