package org.example.apprrhh.notificacion.application.channel;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.apprrhh.notificacion.domain.Notificacion;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Component;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;

@Component
@RequiredArgsConstructor
@Slf4j
public class EmailNotificationChannel implements NotificacionChannel {

    private final JavaMailSender mailSender;
    private final TemplateEngine templateEngine;

    @Override
    public void enviar(Notificacion n) {
        var email = n.getEmpleado().getUsuario().getEmail();
        if (email == null || email.isBlank()) {
            log.warn("[Email] Email vacío para empleado {}, omitiendo envío", n.getEmpleado().getIdEmpleado());
            return;
        }

        try {
            MimeMessage mimeMessage = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, true, "UTF-8");

            helper.setTo(email);
            helper.setSubject(n.getTitulo() != null ? n.getTitulo() : "Notificación RRHH");
            helper.setFrom("noreply@tu-empresa.com");

            // Procesar plantilla HTML con Thymeleaf
            Context context = new Context();
            context.setVariable("titulo", n.getTitulo() != null ? n.getTitulo() : "Notificación RRHH");
            context.setVariable("mensaje", n.getMensaje());
            String htmlContent = templateEngine.process("DesignEmails/notificacion", context);

            helper.setText(htmlContent, true); // true para HTML

            long startTime = System.currentTimeMillis();
            mailSender.send(mimeMessage);
            long duration = System.currentTimeMillis() - startTime;

            log.debug("[Email] Enviado a {} en {}ms", email, duration);

        } catch (MessagingException ex) {
            log.error("[Email] Error enviando a {}: {}", email, ex.getMessage());
            throw new RuntimeException("Error enviando email", ex);
        }
    }
}