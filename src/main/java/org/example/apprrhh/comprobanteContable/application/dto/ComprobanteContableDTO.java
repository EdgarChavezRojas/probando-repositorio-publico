package org.example.apprrhh.comprobanteContable.application.dto;

import org.example.apprrhh.comprobanteContable.domain.EstadoComprobante;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ComprobanteContableDTO(Long idComprobante,
                                     Long idNomina,
                                     String numero,
                                     LocalDate fecha,
                                     BigDecimal totalDebito,
                                     BigDecimal totalCredito,
                                     EstadoComprobante estado,
                                     Long reversaDe) {
}
