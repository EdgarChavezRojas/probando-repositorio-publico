package org.example.apprrhh.justificacion.application.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record JustificacionRequest(@NotNull Long idEmpleado,
                                   Long idMarc,
                                   Long idJornada,
                                   @NotBlank String tipo,
                                   @NotBlank @Size(max = 500) String motivo) {
}
