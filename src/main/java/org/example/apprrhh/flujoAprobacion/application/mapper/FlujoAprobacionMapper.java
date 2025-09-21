package org.example.apprrhh.flujoAprobacion.application.mapper;

import org.example.apprrhh.flujoAprobacion.application.dto.FlujoAprobacionDTO;
import org.example.apprrhh.flujoAprobacion.application.dto.FlujoAprobacionRequest;
import org.example.apprrhh.flujoAprobacion.domain.FlujoAprobacion;
import org.mapstruct.*;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface FlujoAprobacionMapper {

    FlujoAprobacion toEntity(FlujoAprobacionRequest request);
    @Mapping(source = "idFlujoAprobacion", target = "idFlujoAprobacion")
    FlujoAprobacionDTO toResponse(FlujoAprobacion entity);
}