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
public class EmpleadoEstadoListener {

    private final NotificacionService noti;

    @Async
    @EventListener
    public void onCambioEstado(EmpleadoEstadoEvent ev) {
        String titulo = "Estado de empleado actualizado";
        String msg = "Tu estado de empleado ha cambiado a: " + ev.estado();
        noti.enviar(new EnviarNotificacionRequest(ev.idEmpleado(), CanalNotificacion.PUSH, titulo, msg, null));
    }
}

