package org.example.apprrhh.notificacion.application.event;

import org.example.apprrhh.pagoPersonal.domain.EstadoPago;

public record PagoPersonalEstadoEvent(Long idEmpleado, Long idPago, EstadoPago estado) { }

