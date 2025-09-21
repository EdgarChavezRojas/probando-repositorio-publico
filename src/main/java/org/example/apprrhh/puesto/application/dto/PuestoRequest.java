package org.example.apprrhh.puesto.application.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record PuestoRequest(@NotBlank String titulo,
                            @NotBlank String nivel,
                            @NotNull @Positive Double salarioBase,
                            @NotBlank String descripcion) {
}
