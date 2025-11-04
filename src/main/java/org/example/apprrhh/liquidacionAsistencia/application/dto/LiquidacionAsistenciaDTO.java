package org.example.apprrhh.liquidacionAsistencia.application.dto;


import java.time.LocalDate;

public record LiquidacionAsistenciaDTO(Long idLiquidacionAsistencia,
                                       Long idNomina,
                                       String periodo,
                                       LocalDate fechaProceso,
                                       String estado) {
}
