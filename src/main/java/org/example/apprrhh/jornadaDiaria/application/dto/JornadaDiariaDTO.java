package org.example.apprrhh.jornadaDiaria.application.dto;

import java.time.LocalDate;

public record JornadaDiariaDTO(Long idJornada,
                               Long idEmpleado,
                               LocalDate fecha,
                               int minTrabajados,
                               int minTarde,
                               int minHextra,
                               String estado,
                               String observacion) {
}
