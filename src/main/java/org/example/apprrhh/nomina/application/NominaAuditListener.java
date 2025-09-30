package org.example.apprrhh.nomina.application;

import jakarta.persistence.*;
import lombok.extern.slf4j.Slf4j;
import org.example.apprrhh.nomina.application.dto.NominaAuditoriaDTO;
import org.example.apprrhh.nomina.application.dto.NominaAuditoriaEvent;
import org.example.apprrhh.nomina.domain.Nomina;
import org.example.apprrhh.shared.util.AuditJsonUtil;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;


@Slf4j
@Component
public class NominaAuditListener {

    private static ApplicationEventPublisher eventPublisher;

    /**
     * Inyección estática del event publisher para evitar ciclos de dependencias
     */
    public static void setEventPublisher(ApplicationEventPublisher eventPublisher) {
        NominaAuditListener.eventPublisher = eventPublisher;
    }

    @PostPersist
    public void postPersist(Nomina nomina) {
        publishAuditoriaEvent(nomina, "CREATE", null, createSafeJsonState(nomina));
    }

    @PostUpdate
    public void postUpdate(Nomina nomina) {
        publishAuditoriaEvent(nomina, "UPDATE", null, createSafeJsonState(nomina));
    }

    @PostRemove
    public void postRemove(Nomina nomina) {
        publishAuditoriaEvent(nomina, "DELETE", createSafeJsonState(nomina), null);
    }


    private void publishAuditoriaEvent(Nomina nomina, String accion, String estadoAnterior, String estadoActual) {
        try {
            if (eventPublisher != null) {
                NominaAuditoriaEvent event = new NominaAuditoriaEvent(nomina, accion, estadoAnterior, estadoActual);
                eventPublisher.publishEvent(event);
                log.debug("Evento de auditoría {} publicado para nomina ID: {}", accion, nomina.getIdNomina());
            } else {
                log.warn("EventPublisher no disponible para auditoría de nomina ID: {}", nomina.getIdNomina());
            }
        } catch (Exception e) {
            log.error("Error al publicar evento de auditoría {} para nomina ID: {}, Error: {}",
                     accion, nomina.getIdNomina(), e.getMessage());
        }
    }


    private String createSafeJsonState(Nomina nomina) {
        try {
            NominaAuditoriaDTO dto = NominaAuditoriaDTO.fromEntity(nomina);
            return AuditJsonUtil.toJson(dto);
        } catch (Exception e) {
            log.warn("Error al crear JSON seguro para nomina ID: {}, usando resumen básico",
                    nomina.getIdNomina());
            return AuditJsonUtil.createEntitySummary(nomina);
        }
    }
}
