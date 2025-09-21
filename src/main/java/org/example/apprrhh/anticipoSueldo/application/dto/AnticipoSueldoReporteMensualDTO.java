package org.example.apprrhh.anticipoSueldo.application.dto;

import java.math.BigDecimal;

public record AnticipoSueldoReporteMensualDTO(
    String mes,
    Long cantidad,
    BigDecimal totalMonto,
    Double promedioMonto
) {}

