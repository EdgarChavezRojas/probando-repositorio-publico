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

    private static final String TITULO_PENDIENTE = "Solicitud registrada";
    private static final String TITULO_APROBADA = "Solicitud aprobada";
    private static final String TITULO_RECHAZADA = "Solicitud rechazada";
    private static final String TITULO_CANCELADA = "Solicitud cancelada";
    private static final String MSG_PENDIENTE = "Tu solicitud #%d fue registrada.";
    private static final String MSG_APROBADA = "Tu solicitud #%d fue aprobada.";
    private static final String MSG_RECHAZADA = "Tu solicitud #%d fue rechazada.";
    private static final String MSG_CANCELADA = "Tu solicitud #%d fue cancelada.";

    @Async
    @EventListener
    public void onCambioEstado(SolicitudEstadoEvent ev) {
        String titulo = switch (ev.estado()) {
            case PENDIENTE -> TITULO_PENDIENTE;
            case APROBADA -> TITULO_APROBADA;
            case RECHAZADA -> TITULO_RECHAZADA;
            case CANCELADA -> TITULO_CANCELADA;
        };
        String msg = switch (ev.estado()) {
            case PENDIENTE -> MSG_PENDIENTE.formatted(ev.idSolicitud());
            case APROBADA -> MSG_APROBADA.formatted(ev.idSolicitud());
            case RECHAZADA -> MSG_RECHAZADA.formatted(ev.idSolicitud());
            case CANCELADA -> MSG_CANCELADA.formatted(ev.idSolicitud());
        };
        noti.enviar(new EnviarNotificacionRequest(ev.idEmpleado(), CanalNotificacion.PUSH, titulo, msg, null));
    }
}
