package org.example.apprrhh.puesto.application.mapper;


import org.example.apprrhh.puesto.application.dto.PuestoDTO;
import org.example.apprrhh.puesto.application.dto.PuestoRequest;
import org.example.apprrhh.puesto.domain.Puesto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface PuestoMapper {
    @Mapping(source = "idPuesto", target = "idPuesto")
    PuestoDTO toDto(Puesto puesto);

    Puesto toEntity(PuestoRequest request);

    void updateEntityFromRequest(PuestoRequest request, @MappingTarget Puesto puesto);
}