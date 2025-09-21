package org.example.apprrhh.notificacion.application.event;

import org.example.apprrhh.justificacion.domain.EstadoJustificacion;

public record JustificacionEstadoEvent(Long idEmpleado, Long idJustificacion, EstadoJustificacion estado) { }

