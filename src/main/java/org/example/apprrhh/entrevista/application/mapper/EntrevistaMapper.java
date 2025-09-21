package org.example.apprrhh.entrevista.application.mapper;

import org.example.apprrhh.entrevista.application.dto.EntrevistaDTO;
import org.example.apprrhh.entrevista.application.dto.EntrevistaRequest;
import org.example.apprrhh.entrevista.domain.Entrevista;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring",
unmappedTargetPolicy = org.mapstruct.ReportingPolicy.IGNORE)
public interface EntrevistaMapper {

    @Mapping(target = "idProceso", source = "proceso.idProceso")
    EntrevistaDTO toDTO(Entrevista entity);

    @Mapping(target = "idEntrevista", ignore = true)
    @Mapping(target = "proceso.idProceso", source = "idProceso")
    Entrevista toEntity(EntrevistaRequest request);
}