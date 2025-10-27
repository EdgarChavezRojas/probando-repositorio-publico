package org.example.apprrhh.notificacion.application.dto;

import org.example.apprrhh.notificacion.domain.AccionAuditoria;
import org.example.apprrhh.notificacion.domain.EstadoNotificacion;

public record RegistrarAuditoriaParams(Long idNotificacion, AccionAuditoria accion, Long usuarioId,
                                       String usuarioEmail, String ipOrigen, String userAgent, String detalles,
                                       EstadoNotificacion estadoAnterior, EstadoNotificacion estadoNuevo) {
}