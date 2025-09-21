package org.example.apprrhh.tipoContrato.application.mapper;

import org.example.apprrhh.tipoContrato.application.dto.TipoContratoDTO;
import org.example.apprrhh.tipoContrato.application.dto.TipoContratoRequest;
import org.example.apprrhh.tipoContrato.domain.TipoContrato;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface TipoContratoMapper {

    TipoContratoDTO toDto(TipoContrato tipoContrato);

    @Mapping(target = "idTipoContrato", ignore = true)
    TipoContrato toEntity(TipoContratoRequest request);

    void updateEntityFromRequest(TipoContratoRequest request, @MappingTarget TipoContrato tipoContrato);
}