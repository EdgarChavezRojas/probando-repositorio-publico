package org.example.apprrhh.egresoEmpleado.application.dto;

import java.math.BigDecimal;

public record ConsolidadoEgresoDTO(Long idEmpleado,
                                   String nroDoc,
                                   BigDecimal totalDescuentos,
                                   String periodo) {
}
