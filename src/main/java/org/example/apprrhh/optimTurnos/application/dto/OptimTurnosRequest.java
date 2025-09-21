package org.example.apprrhh.optimTurnos.application.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

public record OptimTurnosRequest(
        @NotBlank(message = "El período no puede estar vacío")
        String periodo,

        @NotBlank(message = "Los parámetros no pueden estar vacíos")
        String parametrosJson,

        @NotBlank(message = "El resultado no puede estar vacío")
        String resultadoJson,

        @NotNull(message = "El modelo es obligatorio")
        Long idModelo
) {}