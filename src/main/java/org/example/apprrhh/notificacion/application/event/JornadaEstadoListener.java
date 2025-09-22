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
public class JornadaEstadoListener {

    private final NotificacionService noti;

    @Async
    @EventListener
    public void onCambioEstado(JornadaEstadoEvent ev) {
        String titulo = switch (ev.estado()) {
            case CALCULADA -> "Jornada calculada";
            case AJUSTADA -> "Jornada ajustada";
        };
        String msg = switch (ev.estado()) {
            case CALCULADA -> "Tu jornada del " + ev.fecha() + " fue calculada.";
            case AJUSTADA -> "Tu jornada del " + ev.fecha() + " fue ajustada.";
        };
        noti.enviar(new EnviarNotificacionRequest(ev.idEmpleado(), CanalNotificacion.INAPP, titulo, msg, null));
    }
}
