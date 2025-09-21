package org.example.apprrhh.flujoAprobacion.application.dto;

import jakarta.validation.constraints.NotBlank;

public record FlujoAprobacionRequest(@NotBlank String nombre,
                                     String descripcion,
                                     Boolean activo) {
}
