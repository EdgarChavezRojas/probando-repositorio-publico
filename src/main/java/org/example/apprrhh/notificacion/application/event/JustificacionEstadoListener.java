package org.example.apprrhh.notificacion.application.event;

import lombok.RequiredArgsConstructor;
import org.example.apprrhh.notificacion.application.NotificacionService;
import org.example.apprrhh.notificacion.application.dto.EnviarNotificacionRequest;
import org.example.apprrhh.notificacion.domain.CanalNotificacion;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class JustificacionEstadoListener {

    private final NotificacionService noti;

    @Async
    @EventListener
    public void onCambioEstado(JustificacionEstadoEvent ev) {
        String titulo = switch (ev.estado()) {
            case PENDIENTE -> "Justificación enviada";
            case APROBADA -> "Justificación aprobada";
            case RECHAZADA -> "Justificación rechazada";
        };
        String msg = switch (ev.estado()) {
            case PENDIENTE -> "Tu justificación fue registrada y está pendiente.";
            case APROBADA -> "Tu justificación fue aprobada.";
            case RECHAZADA -> "Tu justificación fue rechazada.";
        };
        noti.enviar(new EnviarNotificacionRequest(ev.idEmpleado(), CanalNotificacion.PUSH, titulo, msg, null));
    }
}

