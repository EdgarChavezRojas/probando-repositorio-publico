package org.example.apprrhh.LogSistema.application.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Builder;

import java.time.LocalDateTime;

@Builder
public record LogSistemaRequest(
        LocalDateTime fecha,
        @NotBlank String nivel,
        @NotBlank String modulo,
        @NotBlank String mensaje,
        String stacktrace,
        String usuarioAfectedado,
        String endpoint,
        String requestId
) {}

