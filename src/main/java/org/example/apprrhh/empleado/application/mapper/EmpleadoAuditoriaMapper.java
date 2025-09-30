package org.example.apprrhh.empleado.application.mapper;

import org.example.apprrhh.empleado.application.dto.EmpleadoAuditoriaResponse;
import org.example.apprrhh.empleado.domain.EmpleadoAuditoria;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

/**
 * Mapper para convertir entidades de auditoría a DTOs usando MapStruct
 * Spring se encarga automáticamente del mapeo
 */
@Mapper(componentModel = "spring")
public interface EmpleadoAuditoriaMapper {


    @Mapping(source = "idAuditoria", target = "idAuditoria")
    EmpleadoAuditoriaResponse toResponse(EmpleadoAuditoria auditoria);
}
