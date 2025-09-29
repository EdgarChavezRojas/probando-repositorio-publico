package org.example.apprrhh.notificacion.application.channel;

import com.google.firebase.messaging.FirebaseMessaging;
import com.google.firebase.messaging.FirebaseMessagingException;
import com.google.firebase.messaging.Message;
import com.google.firebase.messaging.Notification;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.apprrhh.notificacion.domain.DeviceTokenRepository;
import org.example.apprrhh.notificacion.domain.Notificacion;
import org.example.apprrhh.notificacion.infrastructure.AlertingService;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class PushNotificationChannel implements NotificacionChannel {

    private final FirebaseMessaging firebaseMessaging;
    private final DeviceTokenRepository tokenRepo;
    private final AlertingService alertingService;

    @Override
    public void enviar(Notificacion n) {
        var tokens = tokenRepo.findActivosByEmpleado(n.getEmpleado().getIdEmpleado());
        log.info("[PUSH] tokens={} empleado={}", tokens.size(), n.getEmpleado().getIdEmpleado());

        int tokensEnviados = 0;
        int tokensError = 0;

        for (var t : tokens) {
            try {
                Message msg = Message.builder()
                        .setToken(t.getToken())
                        .setNotification(
                                Notification.builder()
                                        .setTitle(n.getTitulo() != null ? n.getTitulo() : "RRHH")
                                        .setBody(n.getMensaje())
                                        .build()
                        )
                        .putData("idNotificacion", String.valueOf(n.getIdNotificacion()))
                        .putData("canal", "PUSH")
                        .build();

                firebaseMessaging.send(msg);
                tokensEnviados++;

            } catch (FirebaseMessagingException ex) {
                tokensError++;
                log.error("[PUSH] Error enviando a token {}: {}",
                         t.getToken().substring(0, Math.min(10, t.getToken().length())), ex.getMessage());

                // Si es un error de token inválido, desactivar el token
                if (ex.getMessagingErrorCode() != null &&
                    (ex.getMessagingErrorCode().toString().contains("INVALID_ARGUMENT") ||
                     ex.getMessagingErrorCode().toString().contains("UNREGISTERED"))) {
                    t.setActivo(false);
                    tokenRepo.save(t);
                    log.info("[PUSH] Token desactivado por inválido: {}",
                            t.getToken().substring(0, Math.min(10, t.getToken().length())));
                }
            } catch (Exception ex) {
                tokensError++;
                log.error("[PUSH] Error inesperado enviando a token: {}", ex.getMessage(), ex);
            }
        }

        // Enviar alerta si hay muchos errores
        if (tokensError > 0 && !tokens.isEmpty()) {
            double errorRate = (double) tokensError / tokens.size();
            if (errorRate > 0.5) { // Más del 50% de errores
                alertingService.enviarAlertaFirebaseError(
                    String.format("Alta tasa de errores: %d/%d tokens fallidos", tokensError, tokens.size()),
                    tokensError);
            }
        }

        // Si no se pudo enviar a ningún token, lanzar excepción
        if (tokensEnviados == 0 && !tokens.isEmpty()) {
            throw new RuntimeException("No se pudo enviar push notification a ningún dispositivo");
        }

        log.info("[PUSH] Enviado exitosamente: {}/{} tokens", tokensEnviados, tokens.size());
    }
}