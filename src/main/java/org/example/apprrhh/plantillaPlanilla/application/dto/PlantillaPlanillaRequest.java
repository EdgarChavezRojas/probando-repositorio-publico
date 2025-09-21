package org.example.apprrhh.plantillaPlanilla.application.dto;

import jakarta.validation.constraints.NotBlank;

public record PlantillaPlanillaRequest(@NotBlank String nombre,
                                       String descripcion,
                                       @NotBlank String estructuraJson) {
}
