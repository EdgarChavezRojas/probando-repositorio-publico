package org.example.apprrhh.solicitud.application.dto;

import org.example.apprrhh.solicitud.domain.EstadoSolicitud;
import org.example.apprrhh.solicitud.domain.TipoSolicitud;

import java.time.LocalDate;

public record SolicitudDTO(Long idSolicitud,
                           Long idEmpleado,
                           TipoSolicitud tipo,
                           LocalDate fechaSolicitud,
                           LocalDate desde,
                           LocalDate hasta,
                           EstadoSolicitud estado,
                           String motivo) {
}
