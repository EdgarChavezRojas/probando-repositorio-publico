package org.example.apprrhh.okr.application.mapper;

import org.example.apprrhh.okr.application.dto.OKRDTO;
import org.example.apprrhh.okr.application.dto.OKRRequest;
import org.example.apprrhh.okr.domain.OKR;
import org.mapstruct.*;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface OKRMapper {

    @Mapping(target = "idEvaluacion", source = "evaluacion.idEvaluacion")
    OKRDTO toDTO(OKR entity);

    @Mapping(target = "idOkr", ignore = true)
    @Mapping(target = "evaluacion.idEvaluacion", source = "idEvaluacion")
    OKR toEntity(OKRRequest dto);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "evaluacion.idEvaluacion", source = "idEvaluacion")
    void updateFromDto(OKRRequest dto, @MappingTarget OKR entity);
}