package org.example.apprrhh.horarioEmpleado.application.dto;

import jakarta.validation.constraints.*;
import java.time.LocalTime;

public record HorarioEmpleadoRequest(
        @NotNull(message = "El id del empleado es obligatorio")
        Long idEmpleado,

        @NotNull(message = "El id del calendario laboral es obligatorio")
        Long idCal,

        @NotNull(message = "El id de la regla de asistencia es obligatorio")
        Long idRegla,

        @NotNull(message = "El día de la semana es obligatorio")
        @Min(value = 0, message = "El día debe ser entre 0 y 6")
        @Max(value = 6, message = "El día debe ser entre 0 y 6")
        Integer diaSemana,

        @NotNull(message = "La hora de inicio es obligatoria")
        LocalTime horaInicio,

        @NotNull(message = "La hora de fin es obligatoria")
        LocalTime horaFin,

        @PositiveOrZero(message = "La tolerancia debe ser mayor o igual a 0")
        Integer toleranciaMinOverride,

        @NotNull(message = "El campo obligatorio no puede ser nulo")
        Boolean obligatorio
) {}