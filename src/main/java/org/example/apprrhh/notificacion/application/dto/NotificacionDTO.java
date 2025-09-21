package org.example.apprrhh.notificacion.application.dto;

import org.example.apprrhh.notificacion.domain.CanalNotificacion;
import org.example.apprrhh.notificacion.domain.EstadoNotificacion;

import java.time.LocalDateTime;

public record NotificacionDTO(Long idNotificacion,
                              Long idEmpleado,
                              CanalNotificacion canal,
                              String titulo,
                              String mensaje,
                              String dataJson,
                              LocalDateTime fechaEnvio,
                              EstadoNotificacion estado) {
}
