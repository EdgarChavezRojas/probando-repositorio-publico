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
public class IngresoEmpleadoEstadoListener {

    private final NotificacionService noti;

    @Async
    @EventListener
    public void onCambioEstado(IngresoEmpleadoEstadoEvent ev) {
        String titulo = switch (ev.estado()) {
            case PENDIENTE -> "Ingreso pendiente";
            case APROBADO -> "Ingreso aprobado";
            case RECHAZADO -> "Ingreso rechazado";
        };
        String msg = switch (ev.estado()) {
            case PENDIENTE -> "Tu proceso de ingreso está pendiente.";
            case APROBADO -> "Tu ingreso ha sido aprobado. ¡Bienvenido!";
            case RECHAZADO -> "Tu ingreso ha sido rechazado.";
        };
        noti.enviar(new EnviarNotificacionRequest(ev.idEmpleado(), CanalNotificacion.PUSH, titulo, msg, null));
    }
}

