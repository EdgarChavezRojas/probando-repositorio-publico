package org.example.apprrhh.notificacion.application.event;

import org.example.apprrhh.solicitud.domain.EstadoSolicitud;

public record SolicitudEstadoEvent(Long idEmpleado, Long idSolicitud, EstadoSolicitud estado) { }

