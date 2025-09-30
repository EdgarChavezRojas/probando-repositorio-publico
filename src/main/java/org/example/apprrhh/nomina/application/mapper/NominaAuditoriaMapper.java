package org.example.apprrhh.nomina.application.mapper;

import org.example.apprrhh.nomina.application.dto.NominaAuditoriaResponse;
import org.example.apprrhh.nomina.domain.NominaAuditoria;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

/**
 * Mapper para convertir entidades de auditoría a DTOs usando MapStruct
 * Spring se encarga automáticamente del mapeo
 */
@Mapper(componentModel = "spring")
public interface NominaAuditoriaMapper {

    /**
     * Convierte entidad de auditoría a DTO de respuesta automáticamente
     * MapStruct genera la implementación en tiempo de compilación
     */
    @Mapping(source = "idAuditoria", target = "idAuditoria")
    NominaAuditoriaResponse toResponse(NominaAuditoria auditoria);
}
