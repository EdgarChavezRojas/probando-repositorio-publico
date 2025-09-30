package org.example.apprrhh.solicitud.application;

import jakarta.persistence.*;
import lombok.extern.slf4j.Slf4j;
import org.example.apprrhh.solicitud.application.dto.SolicitudAuditoriaEvent;
import org.example.apprrhh.solicitud.application.dto.SolicitudAuditoriaDTO;
import org.example.apprrhh.solicitud.domain.Solicitud;
import org.example.apprrhh.shared.util.AuditJsonUtil;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;


@Slf4j
@Component
public class SolicitudAuditListener {

    private static ApplicationEventPublisher eventPublisher;

    /**
     * Inyección estática del event publisher para evitar ciclos de dependencias
     */
    public static void setEventPublisher(ApplicationEventPublisher eventPublisher) {
        SolicitudAuditListener.eventPublisher = eventPublisher;
    }

    @PostPersist
    public void postPersist(Solicitud solicitud) {
        publishAuditoriaEvent(solicitud, "CREATE", null, createSafeJsonState(solicitud));
    }

    @PostUpdate
    public void postUpdate(Solicitud solicitud) {
        publishAuditoriaEvent(solicitud, "UPDATE", null, createSafeJsonState(solicitud));
    }

    @PostRemove
    public void postRemove(Solicitud solicitud) {
        publishAuditoriaEvent(solicitud, "DELETE", createSafeJsonState(solicitud), null);
    }


    private void publishAuditoriaEvent(Solicitud solicitud, String accion, String estadoAnterior, String estadoActual) {
        try {
            if (eventPublisher != null) {
                SolicitudAuditoriaEvent event = new SolicitudAuditoriaEvent(solicitud, accion, estadoAnterior, estadoActual);
                eventPublisher.publishEvent(event);
                log.debug("Evento de auditoría {} publicado para solicitud ID: {}", accion, solicitud.getIdSolicitud());
            } else {
                log.warn("EventPublisher no disponible para auditoría de solicitud ID: {}", solicitud.getIdSolicitud());
            }
        } catch (Exception e) {
            log.error("Error al publicar evento de auditoría {} para solicitud ID: {}, Error: {}",
                     accion, solicitud.getIdSolicitud(), e.getMessage());
        }
    }


    private String createSafeJsonState(Solicitud solicitud) {
        try {
            SolicitudAuditoriaDTO dto = SolicitudAuditoriaDTO.fromEntity(solicitud);
            return AuditJsonUtil.toJson(dto);
        } catch (Exception e) {
            log.warn("Error al crear JSON seguro para solicitud ID: {}, usando resumen básico",
                    solicitud.getIdSolicitud());
            return AuditJsonUtil.createEntitySummary(solicitud);
        }
    }
}
