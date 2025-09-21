package org.example.apprrhh.historialAntiguedadEmp.application.dto;

import java.math.BigDecimal;

public record HistorialAntiguedadEmpDTO(Long idHist,
                                        Long idEmpleado,
                                        Integer aniosCalc,
                                        BigDecimal porcentajeAplicado,
                                        String periodo) {
}
