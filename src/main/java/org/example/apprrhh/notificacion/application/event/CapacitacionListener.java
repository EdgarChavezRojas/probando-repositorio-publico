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
public class CapacitacionListener {

    private final NotificacionService noti;

    @Async
    @EventListener
    public void onCapacitacion(CapacitacionEvent ev) {
        String titulo = switch (ev.accion().toUpperCase()) {
            case "ASIGNADA" -> "Capacitación asignada";
            case "REPROGRAMADA" -> "Capacitación reprogramada";
            case "CANCELADA" -> "Capacitación cancelada";
            case "FINALIZADA" -> "Capacitación finalizada";
            default -> "Capacitación";
        };
        String msg = switch (ev.accion().toUpperCase()) {
            case "ASIGNADA" -> "Se te asignó la capacitación: " + ev.titulo() + " para el " + ev.fecha() + ".";
            case "REPROGRAMADA" -> "Se reprogramó la capacitación: " + ev.titulo() + " para el " + ev.fecha() + ".";
            case "CANCELADA" -> "Se canceló la capacitación: " + ev.titulo() + ".";
            case "FINALIZADA" -> "Finalizaste la capacitación: " + ev.titulo() + ".";
            default -> ev.titulo();
        };
        noti.enviar(new EnviarNotificacionRequest(ev.idEmpleado(), CanalNotificacion.INAPP, titulo, msg, null));
    }
}
