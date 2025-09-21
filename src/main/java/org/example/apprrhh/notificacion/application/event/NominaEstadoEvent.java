package org.example.apprrhh.notificacion.application.event;

import org.example.apprrhh.nomina.domain.EstadoNomina;

public record NominaEstadoEvent(Long idEmpleado, Long idNomina, EstadoNomina estado, String periodo) { }

