package org.example.apprrhh.notificacion.application.channel;

import org.example.apprrhh.notificacion.domain.Notificacion;

public interface NotificacionChannel {
    void enviar(Notificacion notificacion);
}
