package org.example.apprrhh.documento.application.mapper;

import org.example.apprrhh.documento.application.dto.DocumentoAuditoriaResponse;
import org.example.apprrhh.documento.domain.DocumentoAuditoria;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

/**
 * Mapper para convertir entidades de auditoría a DTOs usando MapStruct
 * Spring se encarga automáticamente del mapeo
 */
@Mapper(componentModel = "spring")
public interface DocumentoAuditoriaMapper {

    /**
     * Convierte entidad de auditoría a DTO de respuesta automáticamente
     * MapStruct genera la implementación en tiempo de compilación
     */
    @Mapping(source = "idAuditoria", target = "idAuditoria")
    DocumentoAuditoriaResponse toResponse(DocumentoAuditoria auditoria);
}
