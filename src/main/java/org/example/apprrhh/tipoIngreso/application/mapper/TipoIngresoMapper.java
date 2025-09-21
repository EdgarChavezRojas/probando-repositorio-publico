package org.example.apprrhh.tipoIngreso.application.mapper;

import org.example.apprrhh.tipoIngreso.application.dto.TipoIngresoDTO;
import org.example.apprrhh.tipoIngreso.application.dto.TipoIngresoRequest;
import org.example.apprrhh.tipoIngreso.domain.TipoIngreso;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring",
unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface TipoIngresoMapper {
    TipoIngreso toEntity(TipoIngresoRequest req);
    TipoIngresoDTO toResponse(TipoIngreso entity);
}