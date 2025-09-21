package org.example.apprrhh.plantillaPlanilla.application.mapper;

import org.example.apprrhh.plantillaPlanilla.application.dto.PlantillaPlanillaDTO;
import org.example.apprrhh.plantillaPlanilla.application.dto.PlantillaPlanillaRequest;
import org.example.apprrhh.plantillaPlanilla.domain.PlantillaPlanilla;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring",
unmappedTargetPolicy = org.mapstruct.ReportingPolicy.IGNORE)
public interface PlantillaPlanillaMapper {
    PlantillaPlanilla toEntity(PlantillaPlanillaRequest req);
    PlantillaPlanillaDTO toResponse(PlantillaPlanilla entity);
}