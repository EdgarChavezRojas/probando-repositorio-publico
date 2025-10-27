package org.example.apprrhh.notificacion.application.channel;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.apprrhh.notificacion.domain.Notificacion;
import org.example.apprrhh.notificacion.infrastructure.AlertingService;
import org.example.apprrhh.notificacion.infrastructure.NotificacionException;
import org.springframework.messaging.MessagingException;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class InAppNotificationChannel implements NotificacionChannel {

    private final SimpMessagingTemplate websocket;
    private final AlertingService alertingService;

    @Override
    public void enviar(Notificacion n) {
        String destination = "/topic/notif/%d".formatted(n.getEmpleado().getIdEmpleado());
        log.info("[INAPP] -> {} msgLen={}", destination, n.getMensaje() != null ? n.getMensaje().length() : 0);

        try {
            websocket.convertAndSend(destination, n.getMensaje());
            log.debug("[INAPP] Mensaje enviado exitosamente a {}", destination);
        } catch (MessagingException ex) {
            log.error("[INAPP] Error enviando WebSocket a {}: {}", destination, ex.getMessage(), ex);

            // Enviar alerta por error en WebSocket
            alertingService.enviarAlertaWebSocketError(
                    "Error enviando a %s: %s".formatted(destination, ex.getMessage()), 1);

            throw new NotificacionException("Error enviando notificación WebSocket: %s".formatted(ex.getMessage()));
        } catch (Exception ex) {
            log.error("[INAPP] Error inesperado en WebSocket: {}", ex.getMessage(), ex);

            // Enviar alerta por error inesperado
            alertingService.enviarAlertaWebSocketError(
                    "Error inesperado: %s".formatted(ex.getMessage()), 1);

            throw new NotificacionException("Error inesperado en WebSocket: %s".formatted(ex.getMessage()));
        }
    }
}