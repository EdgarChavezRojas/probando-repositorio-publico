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
public class BoletaPagoDisponibleListener {

    private final NotificacionService noti;

    @Async
    @EventListener
    public void onDisponible(BoletaPagoDisponibleEvent ev) {
        String titulo = "Boleta de pago disponible";
        String msg = "Tu boleta del período " + ev.periodo() + " ya está disponible.";
        noti.enviar(new EnviarNotificacionRequest(ev.idEmpleado(), CanalNotificacion.PUSH, titulo, msg, null));
    }
}

