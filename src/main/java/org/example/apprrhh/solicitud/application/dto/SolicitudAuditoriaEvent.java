package org.example.apprrhh.solicitud.application.dto;

import org.example.apprrhh.solicitud.domain.Solicitud;

public record SolicitudAuditoriaEvent(Solicitud solicitud, String accion, String estadoAnterior, String estadoActual) {
}
