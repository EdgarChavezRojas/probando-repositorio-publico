package org.example.apprrhh.notificacion.application.event;

import org.example.apprrhh.vacante.domain.EstadoVacante;

public record VacanteEstadoEvent(Long idEmpleado, Long idVacante, EstadoVacante estado, String tituloVacante) { }

