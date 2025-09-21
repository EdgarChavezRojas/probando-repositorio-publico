package org.example.apprrhh.prediccionRotacion.application.mapper;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.apprrhh.prediccionRotacion.application.dto.PrediccionRotacionDTO;
import org.example.apprrhh.prediccionRotacion.application.dto.PrediccionRotacionRequest;
import org.example.apprrhh.prediccionRotacion.domain.PrediccionRotacion;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

import java.util.Map;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface PrediccionRotacionMapper {

    @Mapping(target = "idEmpleado", source = "empleado.idEmpleado")
    @Mapping(target = "nroDocEmpleado", source = "empleado.nroDoc")
    @Mapping(target = "idModelo", source = "modeloIA.idModelo")
    @Mapping(target = "nombreModelo", source = "modeloIA.nombre")
    @Mapping(target = "explicabilidad", expression = "java(parseExplicabilidad(entity.getExplicabilidadJson()))")
    PrediccionRotacionDTO toDTO(PrediccionRotacion entity);

    @Mapping(target = "idPred", ignore = true)
    @Mapping(target = "empleado.idEmpleado", source = "idEmpleado")
    @Mapping(target = "modeloIA.idModelo", source = "idModelo")
    @Mapping(target = "explicabilidadJson", source = "explicabilidadJson")
    PrediccionRotacion toEntity(PrediccionRotacionRequest request);

    default Map<String, Object> parseExplicabilidad(String json) {
        try {
            return new ObjectMapper().readValue(json, new TypeReference<>() {});
        } catch (Exception e) {
            return Map.of("error", "No se pudo parsear explicabilidad");
        }
    }
}