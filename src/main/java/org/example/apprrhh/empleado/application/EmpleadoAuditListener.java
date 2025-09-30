package org.example.apprrhh.empleado.application;

import jakarta.persistence.*;
import lombok.extern.slf4j.Slf4j;
import org.example.apprrhh.empleado.application.dto.EmpleadoAuditoriaDto;
import org.example.apprrhh.empleado.application.dto.EmpleadoAuditoriaEvent;
import org.example.apprrhh.empleado.domain.Empleado;
import org.example.apprrhh.shared.util.AuditJsonUtil;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

/**
 * EntityListener para empleados - SIN DEPENDENCIAS JPA
 * Publica eventos de auditoría para evitar ciclos de dependencias
 * Usa DTOs simples para evitar referencias cíclicas en JSON
 */
@Slf4j
@Component
public class EmpleadoAuditListener {

    private static ApplicationEventPublisher eventPublisher;

    /**
     * Inyección estática del event publisher para evitar ciclos de dependencias
     */
    public static void setEventPublisher(ApplicationEventPublisher eventPublisher) {
        EmpleadoAuditListener.eventPublisher = eventPublisher;
    }

    @PostPersist
    public void postPersist(Empleado empleado) {
        publishAuditoriaEvent(empleado, "CREATE", null, createSafeJsonState(empleado));
    }

    @PostUpdate
    public void postUpdate(Empleado empleado) {
        publishAuditoriaEvent(empleado, "UPDATE", null, createSafeJsonState(empleado));
    }

    @PostRemove
    public void postRemove(Empleado empleado) {
        publishAuditoriaEvent(empleado, "DELETE", createSafeJsonState(empleado), null);
    }

    /**
     * Publica evento de auditoría de forma asíncrona
     */
    private void publishAuditoriaEvent(Empleado empleado, String accion, String estadoAnterior, String estadoActual) {
        try {
            if (eventPublisher != null) {
                EmpleadoAuditoriaEvent event = new EmpleadoAuditoriaEvent(empleado, accion, estadoAnterior, estadoActual);
                eventPublisher.publishEvent(event);
                log.debug("Evento de auditoría {} publicado para empleado ID: {}", accion, empleado.getIdEmpleado());
            } else {
                log.warn("EventPublisher no disponible para auditoría de empleado ID: {}", empleado.getIdEmpleado());
            }
        } catch (Exception e) {
            log.error("Error al publicar evento de auditoría {} para empleado ID: {}, Error: {}",
                     accion, empleado.getIdEmpleado(), e.getMessage());
        }
    }

    /**
     * Crea un JSON seguro usando DTO sin relaciones complejas
     * Evita referencias cíclicas y profundidad excesiva
     */
    private String createSafeJsonState(Empleado empleado) {
        try {
            EmpleadoAuditoriaDto dto = EmpleadoAuditoriaDto.fromEntity(empleado);
            return AuditJsonUtil.toJson(dto);
        } catch (Exception e) {
            log.warn("Error al crear JSON seguro para empleado ID: {}, usando resumen básico",
                    empleado.getIdEmpleado());
            return AuditJsonUtil.createEntitySummary(empleado);
        }
    }
}
