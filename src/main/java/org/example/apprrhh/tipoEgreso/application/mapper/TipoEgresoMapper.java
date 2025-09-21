package org.example.apprrhh.tipoEgreso.application.mapper;

import org.example.apprrhh.tipoEgreso.application.dto.TipoEgresoDTO;
import org.example.apprrhh.tipoEgreso.application.dto.TipoEgresoRequest;
import org.example.apprrhh.tipoEgreso.domain.TipoEgreso;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring",
unmappedTargetPolicy = org.mapstruct.ReportingPolicy.IGNORE)
public interface TipoEgresoMapper {
    TipoEgreso toEntity(TipoEgresoRequest req);
    TipoEgresoDTO toResponse(TipoEgreso entity);
}