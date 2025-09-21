package org.example.apprrhh.sucursal.application.mapper;

import org.example.apprrhh.sucursal.application.dto.SucursalDTO;
import org.example.apprrhh.sucursal.application.dto.SucursalRequest;
import org.example.apprrhh.sucursal.domain.Sucursal;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface SucursalMapper {
    @Mapping(source = "idSucursal", target = "idSucursal")
    SucursalDTO toDto(Sucursal sucursal);

    Sucursal toEntity(SucursalRequest request);

    void updateEntityFromRequest(SucursalRequest request, @MappingTarget Sucursal sucursal);
}
