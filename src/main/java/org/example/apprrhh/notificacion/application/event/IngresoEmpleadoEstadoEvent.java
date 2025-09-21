package org.example.apprrhh.notificacion.application.event;

import org.example.apprrhh.ingresoEmpleado.domain.EstadoIngreso;

public record IngresoEmpleadoEstadoEvent(Long idEmpleado, Long idIngreso, EstadoIngreso estado) { }

