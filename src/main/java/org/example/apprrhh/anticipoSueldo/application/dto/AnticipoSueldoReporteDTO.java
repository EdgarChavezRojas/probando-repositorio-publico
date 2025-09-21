package org.example.apprrhh.anticipoSueldo.application.dto;

import org.example.apprrhh.anticipoSueldo.domain.EstadoAnticipo;

import java.math.BigDecimal;

public record AnticipoSueldoReporteDTO(
    EstadoAnticipo estado,
    Long cantidad,
    BigDecimal totalMonto,
    Double promedioMonto
) {}
