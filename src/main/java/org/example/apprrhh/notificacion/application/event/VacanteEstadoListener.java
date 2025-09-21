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
public class VacanteEstadoListener {

    private final NotificacionService noti;

    @Async
    @EventListener
    public void onCambioEstado(VacanteEstadoEvent ev) {
        String titulo = switch (ev.estado()) {
            case ABIERTA -> "Vacante abierta";
            case EN_PROCESO -> "Vacante en proceso";
            case CERRADA -> "Vacante cerrada";
        };
        String msg = switch (ev.estado()) {
            case ABIERTA -> "Se abrió la vacante: " + ev.tituloVacante() + ".";
            case EN_PROCESO -> "La vacante sigue en proceso: " + ev.tituloVacante() + ".";
            case CERRADA -> "La vacante fue cerrada: " + ev.tituloVacante() + ".";
        };
        noti.enviar(new EnviarNotificacionRequest(ev.idEmpleado(), CanalNotificacion.PUSH, titulo, msg, null));
    }
}

