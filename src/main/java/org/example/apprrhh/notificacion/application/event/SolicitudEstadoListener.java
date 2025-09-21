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
public class SolicitudEstadoListener {

    private final NotificacionService noti;

    @Async
    @EventListener
    public void onCambioEstado(SolicitudEstadoEvent ev) {
        String titulo = switch (ev.estado()) {
            case PENDIENTE -> "Solicitud registrada";
            case APROBADA -> "Solicitud aprobada";
            case RECHAZADA -> "Solicitud rechazada";
            case CANCELADA -> "Solicitud cancelada";
        };
        String msg = switch (ev.estado()) {
            case PENDIENTE -> "Tu solicitud #" + ev.idSolicitud() + " fue registrada.";
            case APROBADA -> "Tu solicitud #" + ev.idSolicitud() + " fue aprobada.";
            case RECHAZADA -> "Tu solicitud #" + ev.idSolicitud() + " fue rechazada.";
            case CANCELADA -> "Tu solicitud #" + ev.idSolicitud() + " fue cancelada.";
        };
        noti.enviar(new EnviarNotificacionRequest(ev.idEmpleado(), CanalNotificacion.PUSH, titulo, msg, null));
    }
}

