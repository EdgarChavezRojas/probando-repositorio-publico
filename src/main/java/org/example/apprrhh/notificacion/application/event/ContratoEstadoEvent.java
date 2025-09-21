package org.example.apprrhh.notificacion.application.event;

import org.example.apprrhh.contrato.domain.EstadoContrato;

public record ContratoEstadoEvent(Long idEmpleado, Long idContrato, EstadoContrato estado) { }

