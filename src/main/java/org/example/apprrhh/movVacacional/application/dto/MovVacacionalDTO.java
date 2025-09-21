package org.example.apprrhh.movVacacional.application.dto;

import java.time.LocalDate;

public record MovVacacionalDTO(Long idMov,
                               Long idEmpleado,
                               Long idPolitica,
                               String tipo,
                               int dias,
                               LocalDate fecha,
                               String origen,
                               Long idOrigen) {
}
