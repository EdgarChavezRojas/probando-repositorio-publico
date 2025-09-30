package org.example.apprrhh.solicitud.application.dto;

import java.time.LocalDate;


public record SolicitudAuditoriaDTO(
        Long idSolicitud,
        Long idEmpleado,
        String tipo,
        LocalDate fechaSolicitud,
        LocalDate desde,
        LocalDate hasta,
        String estado,
        String motivo
) {

    public static SolicitudAuditoriaDTO fromEntity(org.example.apprrhh.solicitud.domain.Solicitud solicitud) {
        if (solicitud == null) return null;

        return new SolicitudAuditoriaDTO(
                solicitud.getIdSolicitud(),
                solicitud.getEmpleado() != null ? solicitud.getEmpleado().getIdEmpleado() : null,
                solicitud.getTipo() != null ? solicitud.getTipo().name() : null,
                solicitud.getFechaSolicitud(),
                solicitud.getDesde(),
                solicitud.getHasta(),
                solicitud.getEstado() != null ? solicitud.getEstado().name() : null,
                solicitud.getMotivo()
        );
    }
}
