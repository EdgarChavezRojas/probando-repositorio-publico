package org.example.apprrhh.historialAntiguedadEmp.application.dto;

import java.math.BigDecimal;

public record ResumenAntiguedadDTO(
        Long idEmpleado,
        Long totalPeriodos,
        Integer maxAniosCalculados,
        Double promedioPorcentaje,
        BigDecimal ultimoPorcentaje
) {
    public ResumenAntiguedadDTO(Long idEmpleado, Long totalPeriodos, Integer maxAniosCalculados, Double promedioPorcentaje) {
        this(idEmpleado, totalPeriodos, maxAniosCalculados, promedioPorcentaje, null);
    }
}
