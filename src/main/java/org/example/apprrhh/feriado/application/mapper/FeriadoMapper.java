package org.example.apprrhh.feriado.application.mapper;

import org.example.apprrhh.feriado.application.dto.FeriadoDTO;
import org.example.apprrhh.feriado.application.dto.FeriadoRequest;
import org.example.apprrhh.feriado.domain.Feriado;
import org.mapstruct.*;

@Mapper(componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface FeriadoMapper {
    @Mapping(source = "idFeriado", target = "idFeriado")
    @Mapping(target = "sucursal", source = "sucursal")
    FeriadoDTO toDto(Feriado feriado);

    @Mapping(target = "idFeriado", ignore = true)
    @Mapping(target = "sucursal.idSucursal", source = "sucursalId") // Se manejará en el servicio
    Feriado toEntity(FeriadoRequest request);

    @Mapping(target = "sucursal.idSucursal", source = "sucursalId") // Se manejará en el servicio
    void updateEntityFromRequest(FeriadoRequest request, @MappingTarget Feriado feriado);
}