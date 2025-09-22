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
public class CalendarioLaboralListener {

    private final NotificacionService noti;

    @Async
    @EventListener
    public void onEvento(CalendarioLaboralEvent ev) {
        noti.enviar(new EnviarNotificacionRequest(
                ev.idEmpleado(),
                CanalNotificacion.INAPP,
                ev.titulo(),
                ev.mensaje(),
                null
        ));
    }
}
