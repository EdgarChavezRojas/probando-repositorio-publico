package org.example.apprrhh.notificacion.application.event;

import org.example.apprrhh.jornadaDiaria.domain.EstadoJornada;

public record JornadaEstadoEvent(Long idEmpleado, Long idJornada, EstadoJornada estado, String fecha) { }

