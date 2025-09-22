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
public class EvaluacionDesempenoCreadaListener {

    private final NotificacionService noti;

    @Async
    @EventListener
    public void onCreada(EvaluacionDesempenoCreadaEvent ev) {
        String titulo = "Evaluación disponible";
        String msg = "Ya puedes revisar tu evaluación del período " + ev.periodo();
        noti.enviar(new EnviarNotificacionRequest(ev.idEmpleado(), CanalNotificacion.PUSH, titulo, msg, null));
    }
}

