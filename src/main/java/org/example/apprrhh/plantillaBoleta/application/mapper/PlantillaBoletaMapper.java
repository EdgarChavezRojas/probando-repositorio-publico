package org.example.apprrhh.plantillaBoleta.application.mapper;

import org.example.apprrhh.plantillaBoleta.application.dto.PlantillaBoletaDTO;
import org.example.apprrhh.plantillaBoleta.application.dto.PlantillaBoletaRequest;
import org.example.apprrhh.plantillaBoleta.domain.PlantillaBoleta;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;


@Mapper(componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface PlantillaBoletaMapper {

    PlantillaBoleta toEntity(PlantillaBoletaRequest request);

    PlantillaBoletaDTO toResponse(PlantillaBoleta entity);
    void updateEntityFromRequest(PlantillaBoletaRequest request, @MappingTarget PlantillaBoleta entity);

}