package org.example.apprrhh.excepcionHorario.application.dto;


import jakarta.validation.constraints.*;
import java.time.LocalDate;
import java.time.LocalTime;

public record ExcepcionHorarioRequest(
        @NotNull(message = "El id del empleado es obligatorio")
        Long idEmpleado,

        @NotNull(message = "La fecha es obligatoria")
        @FutureOrPresent(message = "La fecha debe ser hoy o futura")
        LocalDate fecha,

        LocalTime horaInicio,
        LocalTime horaFin,

        @NotBlank(message = "El motivo no puede estar vacío")
        @Size(max = 255, message = "El motivo no debe superar los 255 caracteres")
        String motivo
) {}