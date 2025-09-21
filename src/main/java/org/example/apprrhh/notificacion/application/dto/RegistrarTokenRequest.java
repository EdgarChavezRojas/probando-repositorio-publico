package org.example.apprrhh.notificacion.application.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record RegistrarTokenRequest(
        @NotNull Long idEmpleado,
        @NotBlank @Size(max = 255) String token,
        @Size(max = 20) String plataforma
) {}