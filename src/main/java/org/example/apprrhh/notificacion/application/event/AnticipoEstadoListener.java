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
public class AnticipoEstadoListener {

    private final NotificacionService noti;

    @Async
    @EventListener
    public void onCambioEstado(AnticipoEstadoEvent ev) {
        String titulo = switch (ev.estado()) {
            case PENDIENTE -> "Anticipo solicitado";
            case APROBADO -> "Anticipo aprobado";
            case RECHAZADO -> "Anticipo rechazado";
            case PAGADO -> "Anticipo pagado";
        };
        String msg = switch (ev.estado()) {
            case PENDIENTE -> "Tu solicitud de anticipo está pendiente de revisión.";
            case APROBADO -> "Tu solicitud de anticipo fue aprobada.";
            case RECHAZADO -> "Tu solicitud de anticipo fue rechazada.";
            case PAGADO -> "Se registró el pago de tu anticipo.";
        };
        noti.enviar(new EnviarNotificacionRequest(ev.idEmpleado(), CanalNotificacion.PUSH, titulo, msg, null));
    }
}
