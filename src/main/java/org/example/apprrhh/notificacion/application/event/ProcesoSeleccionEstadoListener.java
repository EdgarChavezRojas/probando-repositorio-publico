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
public class ProcesoSeleccionEstadoListener {

    private final NotificacionService noti;

    @Async
    @EventListener
    public void onCambioEstado(ProcesoSeleccionEstadoEvent ev) {
        String titulo = switch (ev.estado()) {
            case EN_REVISION -> "Proceso en revisión";
            case ENTREVISTAS -> "Entrevistas programadas";
            case OFERTA -> "Oferta emitida";
            case DESCARTADO -> "Proceso descartado";
            case CERRADO -> "Proceso cerrado";
        };
        String msg = switch (ev.estado()) {
            case EN_REVISION -> "Tu proceso de selección está en revisión.";
            case ENTREVISTAS -> "Tienes entrevistas programadas en tu proceso.";
            case OFERTA -> "Tienes una oferta en tu proceso de selección.";
            case DESCARTADO -> "Tu postulación fue descartada en este proceso.";
            case CERRADO -> "El proceso de selección ha sido cerrado.";
        };
        noti.enviar(new EnviarNotificacionRequest(ev.idEmpleado(), CanalNotificacion.PUSH, titulo, msg, null));
    }
}

