package org.example.apprrhh.notificacion.application.event;

import org.example.apprrhh.solicitudVacaciones.domain.EstadoSolicitudVacaciones;

public record SolicitudVacacionesEstadoEvent(Long idEmpleado, Long idSolicitud, EstadoSolicitudVacaciones estado, String periodo) { }

