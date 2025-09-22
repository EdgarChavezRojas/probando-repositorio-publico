package org.example.apprrhh.notificacion.application.channel;

import com.google.firebase.messaging.FirebaseMessaging;
import com.google.firebase.messaging.Message;
import com.google.firebase.messaging.Notification;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.apprrhh.notificacion.domain.DeviceTokenRepository;
import org.example.apprrhh.notificacion.domain.Notificacion;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class PushNotificationChannel implements NotificacionChannel {

    private final FirebaseMessaging firebaseMessaging;
    private final DeviceTokenRepository tokenRepo;

    @Override
    public void enviar(Notificacion n) {
        // Enviar a todos los dispositivos activos del empleado
        var tokens = tokenRepo.findActivosByEmpleado(n.getEmpleado().getIdEmpleado());
        log.info("[PUSH] tokens={} empleado={}", tokens.size(), n.getEmpleado().getIdEmpleado());
        for (var t : tokens) {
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
            firebaseMessaging.sendAsync(msg); // no bloquear
        }
    }
}