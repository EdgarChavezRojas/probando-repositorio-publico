package org.example.apprrhh.notificacion.application.event;

import org.example.apprrhh.empleado.domain.EstadoEmpleado;

public record EmpleadoEstadoEvent(Long idEmpleado, EstadoEmpleado estado) { }

