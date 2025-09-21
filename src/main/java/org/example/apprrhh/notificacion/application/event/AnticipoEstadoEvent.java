package org.example.apprrhh.notificacion.application.event;

import org.example.apprrhh.anticipoSueldo.domain.EstadoAnticipo;

public record AnticipoEstadoEvent(Long idEmpleado, Long idAnticipo, EstadoAnticipo estado) { }

