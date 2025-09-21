package org.example.apprrhh.notificacion.application.channel;

import lombok.RequiredArgsConstructor;
import org.example.apprrhh.notificacion.domain.Notificacion;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class InAppNotificationChannel implements NotificacionChannel {

    private final SimpMessagingTemplate websocket;

    @Override
    public void enviar(Notificacion n) {
        // Enviar a un topic por empleado: /topic/notif/{idEmpleado}
        websocket.convertAndSend("/topic/notif/" + n.getEmpleado().getIdEmpleado(), n.getMensaje());
    }
}