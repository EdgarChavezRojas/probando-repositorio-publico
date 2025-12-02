package org.example.apprrhh.notificacion.application.channel;

import com.google.firebase.messaging.FirebaseMessaging;
import com.google.firebase.messaging.FirebaseMessagingException;
import com.google.firebase.messaging.Message;
import com.google.firebase.messaging.Notification;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.apprrhh.notificacion.domain.DeviceToken;
import org.example.apprrhh.notificacion.domain.DeviceTokenRepository;
import org.example.apprrhh.notificacion.domain.Notificacion;
import org.example.apprrhh.notificacion.infrastructure.AlertingService;
import org.example.apprrhh.notificacion.infrastructure.NotificacionException;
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
        TokenEnvioResultado resultado = enviarYProcesarTokens(n, tokens);
        boolean errorCritico = manejarAlertasYRetornarError(tokens, resultado.tokensEnviados(), resultado.tokensError());
        logEnvioFinal(resultado, tokens.size());
        if (errorCritico) {
            throw new NotificacionException("No se pudo enviar push notification a ningún dispositivo");
        }
    }

    private boolean manejarAlertasYRetornarError(java.util.List<DeviceToken> tokens, int tokensEnviados, int tokensError) {
        if (tokensError > 0 && !tokens.isEmpty()) {
            double errorRate = (double) tokensError / tokens.size();
            if (errorRate > 0.5) {
                alertingService.enviarAlertaFirebaseError(
                        String.format("Alta tasa de errores: %d/%d tokens fallidos", tokensError, tokens.size()),
                        tokensError);
            }
        }
        return tokensEnviados == 0 && !tokens.isEmpty();
    }

    private TokenEnvioResultado enviarYProcesarTokens(Notificacion n, java.util.List<DeviceToken> tokens) {
        return tokens.stream()
                .map(t -> enviarPushToken(n, t) ? TokenEnvioResultado.ENVIADO : TokenEnvioResultado.ERROR)
                .reduce(TokenEnvioResultado.ZERO, TokenEnvioResultado::sumar);
    }

    private void logEnvioFinal(TokenEnvioResultado resultado, int totalTokens) {
        log.info("[PUSH] Enviado exitosamente: {}/{} tokens", resultado.tokensEnviados(), totalTokens);
    }

    private boolean enviarPushToken(Notificacion n, DeviceToken t) {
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
            return true;
        } catch (FirebaseMessagingException ex) {
            log.error("[PUSH] Error enviando a token {}: {}",
                    t.getToken().substring(0, Math.min(10, t.getToken().length())), ex.getMessage());
            manejarTokenInvalido(ex, t);
            return false;
        } catch (Exception ex) {
            log.error("[PUSH] Error inesperado enviando a token: {}", ex.getMessage(), ex);
            return false;
        }
    }

    private void manejarTokenInvalido(FirebaseMessagingException ex, org.example.apprrhh.notificacion.domain.DeviceToken t) {
        if (ex.getMessagingErrorCode() != null &&
                (ex.getMessagingErrorCode().toString().contains("INVALID_ARGUMENT") ||
                        ex.getMessagingErrorCode().toString().contains("UNREGISTERED"))) {
            t.setActivo(false);
            tokenRepo.save(t);
            log.info("[PUSH] Token desactivado por inválido: {}",
                    t.getToken().substring(0, Math.min(10, t.getToken().length())));
        }
    }

    private record TokenEnvioResultado(int tokensEnviados, int tokensError) {
        static final TokenEnvioResultado ENVIADO = new TokenEnvioResultado(1, 0);
        static final TokenEnvioResultado ERROR = new TokenEnvioResultado(0, 1);
        static final TokenEnvioResultado ZERO = new TokenEnvioResultado(0, 0);
        TokenEnvioResultado sumar(TokenEnvioResultado otro) {
            return new TokenEnvioResultado(this.tokensEnviados + otro.tokensEnviados, this.tokensError + otro.tokensError);
        }
    }
}