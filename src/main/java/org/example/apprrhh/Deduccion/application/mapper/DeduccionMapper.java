package org.example.apprrhh.Deduccion.application.mapper;

import org.example.apprrhh.Deduccion.application.dto.DeduccionDTO;
import org.example.apprrhh.Deduccion.application.dto.DeduccionRequest;
import org.example.apprrhh.Deduccion.domain.Deduccion;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface DeduccionMapper {

    DeduccionDTO toDto(Deduccion deduccion);

    @Mapping(target = "idDeduccion", ignore = true)
    Deduccion toEntity(DeduccionRequest request);

    void updateEntityFromRequest(DeduccionRequest request, @MappingTarget Deduccion deduccion);
}