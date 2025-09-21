package org.example.apprrhh.notificacion.application.event;

public record DocumentoEvent(Long idEmpleado, Long idDocumento, String titulo, String accion) { }

