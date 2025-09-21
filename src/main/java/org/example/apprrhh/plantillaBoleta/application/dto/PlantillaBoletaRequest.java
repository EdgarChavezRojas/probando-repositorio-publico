package org.example.apprrhh.plantillaBoleta.application.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record PlantillaBoletaRequest(@NotBlank @Size(max = 100) String nombre,
                                     @Size(max = 255) String descripcion,
                                     @NotBlank String estructuraJson) {
}
