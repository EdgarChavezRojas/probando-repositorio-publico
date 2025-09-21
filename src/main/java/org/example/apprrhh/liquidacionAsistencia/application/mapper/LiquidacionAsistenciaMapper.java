package org.example.apprrhh.liquidacionAsistencia.application.mapper;

import org.example.apprrhh.liquidacionAsistencia.application.dto.LiquidacionAsistenciaDTO;
import org.example.apprrhh.liquidacionAsistencia.application.dto.LiquidacionAsistenciaRequest;
import org.example.apprrhh.liquidacionAsistencia.domain.LiquidacionAsistencia;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface LiquidacionAsistenciaMapper {

    @Mapping(target = "idNomina", source = "nomina.idNomina")
    LiquidacionAsistenciaDTO toDTO(LiquidacionAsistencia entity);

    @Mapping(target = "idLiquidacionAsistencia", ignore = true)
    @Mapping(target = "nomina.idNomina", source = "idNomina")
    LiquidacionAsistencia toEntity(LiquidacionAsistenciaRequest request);

    @Mapping(target = "idLiquidacionAsistencia", ignore = true)
    @Mapping(target = "nomina.idNomina", source = "idNomina")
    @Mapping(target = "estado", expression = "java(EstadoLiquidacion.valueOf(request.estado().toUpperCase()))")
    void updateFromRequest(LiquidacionAsistenciaRequest request, @MappingTarget LiquidacionAsistencia entity);
}