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
public class SolicitudVacacionesEstadoListener {

    private final NotificacionService noti;

    @Async
    @EventListener
    public void onCambioEstado(SolicitudVacacionesEstadoEvent ev) {
        String titulo = switch (ev.estado()) {
            case PENDIENTE -> "Solicitud de vacaciones enviada";
            case APROBADA -> "Solicitud de vacaciones aprobada";
            case RECHAZADA -> "Solicitud de vacaciones rechazada";
            case CANCELADA -> "Solicitud de vacaciones cancelada";
        };
        String msg = switch (ev.estado()) {
            case PENDIENTE -> "Tu solicitud quedó PENDIENTE para el período " + ev.periodo();
            case APROBADA -> "Tu solicitud fue APROBADA para el período " + ev.periodo();
            case RECHAZADA -> "Tu solicitud fue RECHAZADA para el período " + ev.periodo();
            case CANCELADA -> "Tu solicitud fue CANCELADA para el período " + ev.periodo();
        };
        noti.enviar(new EnviarNotificacionRequest(ev.idEmpleado(), CanalNotificacion.PUSH, titulo, msg, null));
    }
}

