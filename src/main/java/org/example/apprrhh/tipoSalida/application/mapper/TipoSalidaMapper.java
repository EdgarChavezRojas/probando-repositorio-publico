package org.example.apprrhh.tipoSalida.application.mapper;

import org.example.apprrhh.tipoSalida.application.dto.TipoSalidaDTO;
import org.example.apprrhh.tipoSalida.application.dto.TipoSalidaRequest;
import org.example.apprrhh.tipoSalida.domain.TipoSalida;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring",
unmappedTargetPolicy = org.mapstruct.ReportingPolicy.IGNORE)
public interface TipoSalidaMapper {
    TipoSalida toEntity(TipoSalidaRequest req);
    TipoSalidaDTO toResponse(TipoSalida entity);
}