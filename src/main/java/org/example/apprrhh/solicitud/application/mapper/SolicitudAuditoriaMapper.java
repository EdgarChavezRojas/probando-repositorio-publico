package org.example.apprrhh.solicitud.application.mapper;

import org.example.apprrhh.solicitud.application.dto.SolicitudAuditoriaResponse;
import org.example.apprrhh.solicitud.domain.SolicitudAuditoria;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

/**
 * Mapper para convertir entidades de auditoría a DTOs usando MapStruct
 * Spring se encarga automáticamente del mapeo
 */
@Mapper(componentModel = "spring")
public interface SolicitudAuditoriaMapper {

    /**
     * Convierte entidad de auditoría a DTO de respuesta automáticamente
     * MapStruct genera la implementación en tiempo de compilación
     */
    @Mapping(source = "idAuditoria", target = "idAuditoria")
    SolicitudAuditoriaResponse toResponse(SolicitudAuditoria auditoria);
}
