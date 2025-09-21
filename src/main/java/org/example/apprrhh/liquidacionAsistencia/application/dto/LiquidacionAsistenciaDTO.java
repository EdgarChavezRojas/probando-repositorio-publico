package org.example.apprrhh.liquidacionAsistencia.application.dto;

import org.example.apprrhh.liquidacionAsistencia.domain.EstadoLiquidacion;

import java.time.LocalDate;

public record LiquidacionAsistenciaDTO(Long idLiquidacionAsistencia,
                                       Long idNomina,
                                       String periodo,
                                       LocalDate fechaProceso,
                                       String estado) {
}
