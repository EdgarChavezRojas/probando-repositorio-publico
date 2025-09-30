package org.example.apprrhh.notificacion.application.channel;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.apprrhh.notificacion.domain.Notificacion;

import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class EmailNotificationChannel implements NotificacionChannel {

    private final JavaMailSender mailSender;

    @Override
    public void enviar(Notificacion n) {
        var email = n.getEmpleado().getUsuario().getEmail();
        if (email == null || email.isBlank()) {
            log.warn("[Email] Email vacío para empleado {}, omitiendo envío", n.getEmpleado().getIdEmpleado());
            return;
        }

        try {
            SimpleMailMessage msg = new SimpleMailMessage();
            msg.setTo(email);
            msg.setSubject(n.getTitulo() != null ? n.getTitulo() : "Notificación RRHH");
            msg.setText(n.getMensaje());
            msg.setFrom("noreply@tu-empresa.com"); // Establecer remitente explícito

            long startTime = System.currentTimeMillis();
            mailSender.send(msg);
            long duration = System.currentTimeMillis() - startTime;

            log.debug("[Email] Enviado a {} en {}ms", email, duration);

        } catch (Exception ex) {
            log.error("[Email] Error enviando a {}: {}", email, ex.getMessage());
            throw ex; // Re-lanzar para manejo en el service
        }
    }
}