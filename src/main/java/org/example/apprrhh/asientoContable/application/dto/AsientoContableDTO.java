package org.example.apprrhh.asientoContable.application.dto;

import java.math.BigDecimal;
public record AsientoContableDTO(Long idAsientoContable,
                                 String cuenta,
                                 BigDecimal debe,
                                 BigDecimal haber,
                                 String glosa,
                                 Long idComprobante) {

}
