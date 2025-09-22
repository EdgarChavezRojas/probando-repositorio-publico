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
public class SalidaEmpleadoAutorizadaListener {

    private final NotificacionService noti;

    @Async
    @EventListener
    public void onAutorizada(SalidaEmpleadoAutorizadaEvent ev) {
        String titulo = "Salida autorizada";
        String msg = "Tu salida del día " + ev.fecha() + " fue autorizada.";
        noti.enviar(new EnviarNotificacionRequest(ev.idEmpleado(), CanalNotificacion.PUSH, titulo, msg, null));
    }
}

