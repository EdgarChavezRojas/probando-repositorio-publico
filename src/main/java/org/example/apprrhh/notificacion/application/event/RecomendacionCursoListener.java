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
public class RecomendacionCursoListener {

    private final NotificacionService noti;

    @Async
    @EventListener
    public void onRecomendacion(RecomendacionCursoEvent ev) {
        String titulo = switch (ev.accion().toUpperCase()) {
            case "RECOMENDADA" -> "Curso recomendado";
            case "CREADA" -> "Recomendación creada";
            default -> "Recomendación";
        };
        String msg = switch (ev.accion().toUpperCase()) {
            case "RECOMENDADA" -> "Se te recomienda el curso: %s.".formatted(ev.tituloCurso());
            case "CREADA" -> "Se generó una recomendación para el curso: %s.".formatted(ev.tituloCurso());
            default -> ev.tituloCurso();
        };
        noti.enviar(new EnviarNotificacionRequest(ev.idEmpleado(), CanalNotificacion.PUSH, titulo, msg, null));
    }
}

