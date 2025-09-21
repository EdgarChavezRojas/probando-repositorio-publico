package org.example.apprrhh.optimTurnos.application.mapper;

import org.example.apprrhh.modeloIA.domain.ModeloIA;
import org.example.apprrhh.optimTurnos.application.dto.OptimTurnosDTO;
import org.example.apprrhh.optimTurnos.application.dto.OptimTurnosRequest;
import org.example.apprrhh.optimTurnos.domain.OptimTurnos;
import org.mapstruct.*;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface OptimTurnosMapper {
    @Mapping(target = "idModelo", source = "modelo.idModelo")
    OptimTurnosDTO toDTO(OptimTurnos entity);


    @Mapping(target = "idOpt", ignore = true)
    @Mapping(target = "modelo.idModelo", source = "idModelo")
    OptimTurnos toEntity(OptimTurnosRequest request);


    @Mapping(target = "modelo.idModelo", source = "idModelo")
    void updateFromRequest(OptimTurnosRequest request, @MappingTarget OptimTurnos entity);
}