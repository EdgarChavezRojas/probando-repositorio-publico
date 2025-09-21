package org.example.apprrhh.calendarioLaboral.application.dto;

import java.time.LocalDate;

public record CalendarioLaboralDTO(Long idCal,
                                   String nombre,
                                   String zonaHoraria,
                                   LocalDate vigenteDesde,
                                   LocalDate vigenteHasta) {
}
