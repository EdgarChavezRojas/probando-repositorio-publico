package org.example.apprrhh.modeloIA.application.mapper;

import org.example.apprrhh.modeloIA.application.dto.ModeloIARequest;
import org.example.apprrhh.modeloIA.application.dto.ModeloIADTO;
import org.example.apprrhh.modeloIA.domain.ModeloIA;
import org.example.apprrhh.modeloIA.domain.TipoModelo;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;



import org.mapstruct.*;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE,
imports = {TipoModelo.class})
public interface ModeloIAMapper {

    // Entity → DTO
    @Mapping(target = "tipo", source = "tipo")
    ModeloIADTO toDTO(ModeloIA entity);

    // Request → Entity
    @Mapping(target = "idModelo", ignore = true)
    @Mapping(target = "tipo", expression = "java(TipoModelo.valueOf(request.tipo().toUpperCase()))")
    @Mapping(target = "metricasJson", ignore = true)
    ModeloIA toEntity(ModeloIARequest request);

    // Update
    @Mapping(target = "tipo", expression = "java(TipoModelo.valueOf(request.tipo().toUpperCase()))")
    @Mapping(target = "metricasJson", ignore = true) // se maneja en el service
    void updateFromRequest(ModeloIARequest request, @MappingTarget ModeloIA entity);
}