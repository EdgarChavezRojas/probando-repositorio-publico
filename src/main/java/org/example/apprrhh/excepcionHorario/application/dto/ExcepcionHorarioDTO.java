package org.example.apprrhh.excepcionHorario.application.dto;

import java.time.LocalDate;
import java.time.LocalTime;

public record ExcepcionHorarioDTO(Long idExcepcionHorario,
                                  Long idEmpleado,
                                  LocalDate fecha,
                                  LocalTime horaInicio,
                                  LocalTime horaFin,
                                  String motivo) {
}
