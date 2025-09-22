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
public class DocumentoListener {

    private final NotificacionService noti;

    @Async
    @EventListener
    public void onDocumento(DocumentoEvent ev) {
        String titulo = switch (ev.accion().toUpperCase()) {
            case "ASIGNADO", "CREADO", "PUBLICADO" -> "Documento disponible";
            case "ACTUALIZADO" -> "Documento actualizado";
            case "ELIMINADO" -> "Documento eliminado";
            default -> "Documento";
        };
        String msg = switch (ev.accion().toUpperCase()) {
            case "ASIGNADO", "CREADO", "PUBLICADO" -> "Tienes un nuevo documento: " + ev.titulo() + ".";
            case "ACTUALIZADO" -> "Se actualizó el documento: " + ev.titulo() + ".";
            case "ELIMINADO" -> "Se eliminó el documento: " + ev.titulo() + ".";
            default -> ev.titulo();
        };
        noti.enviar(new EnviarNotificacionRequest(ev.idEmpleado(), CanalNotificacion.EMAIL, titulo, msg, null));
    }
}
