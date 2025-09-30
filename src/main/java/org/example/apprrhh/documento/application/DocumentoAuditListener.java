package org.example.apprrhh.documento.application;

import jakarta.persistence.*;
import lombok.extern.slf4j.Slf4j;
import org.example.apprrhh.documento.application.dto.DocumentoAuditoriaEvent;
import org.example.apprrhh.documento.application.dto.DocumentoAuditoriaDto;
import org.example.apprrhh.documento.domain.Documento;
import org.example.apprrhh.shared.util.AuditJsonUtil;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;


@Slf4j
@Component
public class DocumentoAuditListener {

    private static ApplicationEventPublisher eventPublisher;

    /**
     * Inyección estática del event publisher para evitar ciclos de dependencias
     */
    public static void setEventPublisher(ApplicationEventPublisher eventPublisher) {
        DocumentoAuditListener.eventPublisher = eventPublisher;
    }

    @PostPersist
    public void postPersist(Documento documento) {
        publishAuditoriaEvent(documento, "CREATE", null, createSafeJsonState(documento));
    }

    @PostUpdate
    public void postUpdate(Documento documento) {
        publishAuditoriaEvent(documento, "UPDATE", null, createSafeJsonState(documento));
    }

    @PostRemove
    public void postRemove(Documento documento) {
        publishAuditoriaEvent(documento, "DELETE", createSafeJsonState(documento), null);
    }


    private void publishAuditoriaEvent(Documento documento, String accion, String estadoAnterior, String estadoActual) {
        try {
            if (eventPublisher != null) {
                DocumentoAuditoriaEvent event = new DocumentoAuditoriaEvent(documento, accion, estadoAnterior, estadoActual);
                eventPublisher.publishEvent(event);
                log.debug("Evento de auditoría {} publicado para documento ID: {}", accion, documento.getIdDocumento());
            } else {
                log.warn("EventPublisher no disponible para auditoría de documento ID: {}", documento.getIdDocumento());
            }
        } catch (Exception e) {
            log.error("Error al publicar evento de auditoría {} para documento ID: {}, Error: {}",
                     accion, documento.getIdDocumento(), e.getMessage());
        }
    }


    private String createSafeJsonState(Documento documento) {
        try {
            DocumentoAuditoriaDto dto = DocumentoAuditoriaDto.fromEntity(documento);
            return AuditJsonUtil.toJson(dto);
        } catch (Exception e) {
            log.warn("Error al crear JSON seguro para documento ID: {}, usando resumen básico",
                    documento.getIdDocumento());
            return AuditJsonUtil.createEntitySummary(documento);
        }
    }
}
