package org.example.apprrhh.horarioEmpleado.application.dto;

import java.time.LocalTime;

public record HorarioEmpleadoDTO(Long idHorarioEmpleado,
                                 Long idEmpleado,
                                 Long idCal,
                                 Long idRegla,
                                 Integer diaSemana,
                                 LocalTime horaInicio,
                                 LocalTime horaFin,
                                 Integer toleranciaMinOverride,
                                 Boolean obligatorio) {
}
