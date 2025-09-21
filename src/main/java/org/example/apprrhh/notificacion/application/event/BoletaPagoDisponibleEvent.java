package org.example.apprrhh.notificacion.application.event;

public record BoletaPagoDisponibleEvent(Long idEmpleado, Long idBoleta, String periodo) { }

