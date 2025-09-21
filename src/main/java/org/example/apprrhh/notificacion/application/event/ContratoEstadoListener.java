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
public class ContratoEstadoListener {

    private final NotificacionService noti;

    @Async
    @EventListener
    public void onCambioEstado(ContratoEstadoEvent ev) {
        String titulo = switch (ev.estado()) {
            case VIGENTE -> "Contrato vigente";
            case FINALIZADO -> "Contrato finalizado";
            case RESCINDIDO -> "Contrato rescindido";
        };
        String msg = switch (ev.estado()) {
            case VIGENTE -> "Tu contrato está vigente.";
            case FINALIZADO -> "Tu contrato ha finalizado.";
            case RESCINDIDO -> "Tu contrato ha sido rescindido.";
        };
        noti.enviar(new EnviarNotificacionRequest(ev.idEmpleado(), CanalNotificacion.PUSH, titulo, msg, null));
    }
}

