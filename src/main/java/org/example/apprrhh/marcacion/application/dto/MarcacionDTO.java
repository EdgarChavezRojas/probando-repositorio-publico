package org.example.apprrhh.marcacion.application.dto;

import java.time.LocalDate;
import java.time.LocalTime;

public record MarcacionDTO(Long idMarc,
                           Long idEmpleado,
                           LocalDate fecha,
                           LocalTime hora,
                           String tipo,
                           String origen) {
}
