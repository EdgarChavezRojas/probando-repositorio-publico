package org.example.apprrhh.feature.application.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record FeatureRequest(@NotBlank @Size(max = 100) String nombre,
                             @Size(max = 255) String descripcion) {
}
