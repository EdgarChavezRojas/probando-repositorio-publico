package org.example.apprrhh.notificacion.application.channel;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.apprrhh.notificacion.domain.Notificacion;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class InAppNotificationChannel implements NotificacionChannel {

    private final SimpMessagingTemplate websocket;

    @Override
    public void enviar(Notificacion n) {
        String destination = "/topic/notif/" + n.getEmpleado().getIdEmpleado();
        log.info("[INAPP] -> {} msgLen={}", destination, n.getMensaje() != null ? n.getMensaje().length() : 0);
        websocket.convertAndSend(destination, n.getMensaje());
    }
}