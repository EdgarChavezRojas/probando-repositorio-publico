package org.example.apprrhh.entrevista.application.dto;

import jakarta.validation.constraints.*;

import java.time.LocalDateTime;

public record EntrevistaRequest(@NotNull Long idProceso,
                                @NotNull LocalDateTime fecha,
                                @NotBlank @Size(max = 100) String entrevistador,
                                @Min(0) @Max(100) Integer puntaje,
                                @Size(max = 500) String comentarios) {
}
