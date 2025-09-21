package org.example.apprrhh.pasoFlujo.application.mapper;

import org.example.apprrhh.pasoFlujo.application.dto.PasoFlujoDTO;
import org.example.apprrhh.pasoFlujo.application.dto.PasoFlujoRequest;
import org.example.apprrhh.pasoFlujo.domain.PasoFlujo;
import org.mapstruct.*;

@Mapper(componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.IGNORE
)
public interface PasoFlujoMapper {

    @Mapping(target = "idFlujo", source = "flujoAprobacion.idFlujoAprobacion")
    PasoFlujoDTO toDTO(PasoFlujo entity);

    @Mapping(target = "idPaso", ignore = true)
    @Mapping(target = "flujoAprobacion.idFlujoAprobacion", source = "idFlujo")
    PasoFlujo toEntity(PasoFlujoRequest request);

    @Mapping(target = "idPaso", ignore = true)
    @Mapping(target = "flujoAprobacion.idFlujoAprobacion", source = "idFlujo")
    void updateFromRequest(PasoFlujoRequest request, @MappingTarget PasoFlujo entity);
}