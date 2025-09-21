package org.example.apprrhh.notificacion.application.channel;

import lombok.RequiredArgsConstructor;
import org.example.apprrhh.notificacion.domain.Notificacion;

import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class EmailNotificationChannel implements NotificacionChannel {

    private final JavaMailSender mailSender;

    @Override
    public void enviar(Notificacion n) {

        var email = n.getEmpleado().getUsuario().getEmail();
        if (email == null || email.isBlank()) return;

        SimpleMailMessage msg = new SimpleMailMessage();
        msg.setTo(email);
        msg.setSubject(n.getTitulo() != null ? n.getTitulo() : "Notificación RRHH");
        msg.setText(n.getMensaje());
        mailSender.send(msg);
    }
}