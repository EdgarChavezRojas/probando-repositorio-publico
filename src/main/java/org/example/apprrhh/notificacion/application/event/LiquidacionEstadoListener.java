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
public class LiquidacionEstadoListener {

    private final NotificacionService noti;

    @Async
    @EventListener
    public void onCambioEstado(LiquidacionEstadoEvent ev) {
        String titulo = switch (ev.estado()) {
            case PENDIENTE -> "Liquidación generada";
            case APLICADO -> "Liquidación aplicada";
            case ANULADO -> "Liquidación anulada";
        };
        String msg = switch (ev.estado()) {
            case PENDIENTE -> "Se generó la liquidación del período " + ev.periodo() + ".";
            case APLICADO -> "Se aplicó la liquidación del período " + ev.periodo() + ".";
            case ANULADO -> "Se anuló la liquidación del período " + ev.periodo() + ".";
        };
        noti.enviar(new EnviarNotificacionRequest(ev.idEmpleado(), CanalNotificacion.INAPP, titulo, msg, null));
    }
}
