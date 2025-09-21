package org.example.apprrhh.procesoSeleccion.application.dto;

import jakarta.validation.constraints.NotBlank;

public record EstadoRequest(
        @NotBlank String nuevoEstado
) {}