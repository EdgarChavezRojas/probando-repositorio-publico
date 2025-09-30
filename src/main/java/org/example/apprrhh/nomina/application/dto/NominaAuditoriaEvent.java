package org.example.apprrhh.nomina.application.dto;

import org.example.apprrhh.nomina.domain.Nomina;


public record NominaAuditoriaEvent(Nomina nomina, String accion, String estadoAnterior, String estadoActual) {
}
