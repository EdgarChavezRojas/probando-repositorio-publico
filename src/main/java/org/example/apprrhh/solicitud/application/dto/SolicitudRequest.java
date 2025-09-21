package org.example.apprrhh.solicitud.application.dto;

import jakarta.validation.constraints.*;
import org.example.apprrhh.solicitud.domain.TipoSolicitud;

import java.time.LocalDate;

public record SolicitudRequest(@NotNull Long idEmpleado,
                               @NotNull TipoSolicitud tipo,
                               @NotNull LocalDate fechaSolicitud,
                               LocalDate desde,
                               LocalDate hasta,
                               @NotBlank @Size(max = 500) String motivo) {
}
