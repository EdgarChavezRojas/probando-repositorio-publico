package org.example.apprrhh.notificacion.infrastructure;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.concurrent.ConcurrentHashMap;

@Service
@RequiredArgsConstructor
@Slf4j
public class AlertingService {

    private final JavaMailSender mailSender;

    @Value("${app.alerts.admin-email:admin@empresa.com}")
    private String adminEmail;

    @Value("${app.alerts.enabled:true}")
    private boolean alertsEnabled;

    private final ConcurrentHashMap<String, AlertCounter> errorCounters = new ConcurrentHashMap<>();

    @Async
    public void enviarAlertaRateLimitExcedido(String tipoLimite, String identificador, String ip) {
        enviarAlerta("rate_limit_" + tipoLimite + "_" + identificador,
                "🚨 ALERTA: Rate Limit Excedido - " + tipoLimite,
                "Se ha excedido el rate limit - Tipo: %s, ID: %s, IP: %s",
                tipoLimite, identificador, ip);
    }

    @Async
    public void enviarAlertaFalloNotificacion(Long idNotificacion, String canal, String error, Long idEmpleado) {
        enviarAlerta("notification_failure_" + canal,
                "⚠️ ALERTA: Fallo en Envío - " + canal,
                "Fallo en notificación - ID: %s, Canal: %s, Empleado: %s, Error: %s",
                idNotificacion, canal, idEmpleado, error);
    }

    @Async
    public void enviarAlertaFirebaseError(String error, int tokensAfectados) {
        enviarAlerta("firebase_error",
                "🔥 ALERTA CRÍTICA: Error en Firebase",
                "Error crítico Firebase - Error: %s, Tokens afectados: %d",
                error, tokensAfectados);
    }

    @Async
    public void enviarAlertaWebSocketError(String error, int conexionesAfectadas) {
        enviarAlerta("websocket_error",
                "🌐 ALERTA: Error en WebSocket",
                "Error WebSocket - Error: %s, Conexiones afectadas: %d",
                error, conexionesAfectadas);
    }

    private void enviarAlerta(String alertKey, String asunto, String mensajeTemplate, Object... params) {
        if (!alertsEnabled) return;

        AlertCounter counter = errorCounters.computeIfAbsent(alertKey, k -> new AlertCounter());

        if (counter.shouldAlert()) {
            String mensaje = String.format("""
                %s
                
                Fecha: %s
                Ocurrencias en la última hora: %d
                
                Por favor revise los logs del sistema.
                """,
                String.format(mensajeTemplate, params), LocalDateTime.now(), counter.getCount());

            enviarEmailAlerta(asunto, mensaje);
            log.warn("Alerta enviada: {} - Clave: {}", asunto, alertKey);
        }
    }

    private void enviarEmailAlerta(String asunto, String mensaje) {
        try {
            SimpleMailMessage mail = new SimpleMailMessage();
            mail.setTo(adminEmail);
            mail.setSubject("[NOTIFICACIONES] " + asunto);
            mail.setText(mensaje);
            mail.setFrom("sistema-notificaciones@empresa.com");

            mailSender.send(mail);
            log.info("Email de alerta enviado a: {}", adminEmail);
        } catch (Exception ex) {
            log.error("Error enviando email de alerta: {}", ex.getMessage(), ex);
        }
    }
}
