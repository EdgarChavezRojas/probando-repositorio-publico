package org.example.apprrhh.notificacion.application.event;

public record CapacitacionEvent(Long idEmpleado, Long idCapacitacion, String titulo, String accion, String fecha) { }

