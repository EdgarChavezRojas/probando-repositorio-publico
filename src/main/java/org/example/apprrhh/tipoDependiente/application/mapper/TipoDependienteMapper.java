package org.example.apprrhh.tipoDependiente.application.mapper;

import org.example.apprrhh.tipoDependiente.application.dto.TipoDependienteDTO;
import org.example.apprrhh.tipoDependiente.application.dto.TipoDependienteRequest;
import org.example.apprrhh.tipoDependiente.domain.TipoDependiente;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring",
        unmappedTargetPolicy = org.mapstruct.ReportingPolicy.IGNORE)
public interface TipoDependienteMapper {

    TipoDependiente toEntity(TipoDependienteRequest request);

    TipoDependienteDTO toDto(TipoDependiente entity);
}