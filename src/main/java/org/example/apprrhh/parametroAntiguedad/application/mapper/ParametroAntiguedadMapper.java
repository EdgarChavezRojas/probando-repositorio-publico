package org.example.apprrhh.parametroAntiguedad.application.mapper;

import org.example.apprrhh.parametroAntiguedad.application.dto.ParametroAntiguedadDTO;
import org.example.apprrhh.parametroAntiguedad.application.dto.ParametroAntiguedadRequest;
import org.example.apprrhh.parametroAntiguedad.domain.ParametroAntiguedad;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring",
unmappedTargetPolicy = org.mapstruct.ReportingPolicy.IGNORE)
public interface ParametroAntiguedadMapper {
    ParametroAntiguedad toEntity(ParametroAntiguedadRequest request);
    ParametroAntiguedadDTO toDto(ParametroAntiguedad entity);
}