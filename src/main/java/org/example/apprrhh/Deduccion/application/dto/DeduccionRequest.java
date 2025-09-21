package org.example.apprrhh.Deduccion.application.dto;

import jakarta.validation.constraints.*;

public record DeduccionRequest(
        @NotBlank(message = "El nombre no puede estar vacío")
        @Size(min = 2, max = 50, message = "El nombre debe tener entre 2 y 50 caracteres")
        String nombre,

        @NotBlank(message = "El tipo no puede estar vacío")
        @Size(min = 2, max = 30, message = "El tipo debe tener entre 2 y 30 caracteres")
        String tipo,


        @PositiveOrZero(message = "El porcentaje debe ser positivo o cero")
        Double porcentaje,

        @PositiveOrZero(message = "El monto fijo debe ser positivo o cero")
        Double montoFijo
) {}