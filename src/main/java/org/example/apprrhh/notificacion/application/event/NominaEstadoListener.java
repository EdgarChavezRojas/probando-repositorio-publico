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
public class NominaEstadoListener {

    private final NotificacionService noti;

    @Async
    @EventListener
    public void onCambioEstado(NominaEstadoEvent ev) {
        String titulo = switch (ev.estado()) {
            case BORRADOR -> "Nómina en borrador";
            case PENDIENTE -> "Nómina pendiente";
            case APROBADA -> "Nómina aprobada";
            case CONTABILIZADA -> "Nómina contabilizada";
            case REVERTIDA -> "Nómina revertida";
        };
        String msg = switch (ev.estado()) {
            case BORRADOR -> "Se creó borrador de nómina para el período " + ev.periodo() + ".";
            case PENDIENTE -> "La nómina del período " + ev.periodo() + " está pendiente.";
            case APROBADA -> "La nómina del período " + ev.periodo() + " fue aprobada.";
            case CONTABILIZADA -> "La nómina del período " + ev.periodo() + " fue contabilizada.";
            case REVERTIDA -> "La nómina del período " + ev.periodo() + " fue revertida.";
        };
        noti.enviar(new EnviarNotificacionRequest(ev.idEmpleado(), CanalNotificacion.PUSH, titulo, msg, null));
    }
}

