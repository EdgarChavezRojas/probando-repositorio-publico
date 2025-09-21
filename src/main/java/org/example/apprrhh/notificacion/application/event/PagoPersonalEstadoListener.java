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
public class PagoPersonalEstadoListener {

    private final NotificacionService noti;

    @Async
    @EventListener
    public void onCambioEstado(PagoPersonalEstadoEvent ev) {
        String titulo = switch (ev.estado()) {
            case PENDIENTE -> "Pago pendiente";
            case APLICADO -> "Pago aplicado";
            case ANULADO -> "Pago anulado";
        };
        String msg = switch (ev.estado()) {
            case PENDIENTE -> "Tienes un pago pendiente de aplicación.";
            case APLICADO -> "Se aplicó un pago a tu cuenta.";
            case ANULADO -> "Un pago fue anulado.";
        };
        noti.enviar(new EnviarNotificacionRequest(ev.idEmpleado(), CanalNotificacion.PUSH, titulo, msg, null));
    }
}

