package org.example.apprrhh.analisisSentimiento.application.mapper;

import org.example.apprrhh.analisisSentimiento.application.dto.AnalisisSentimientoDTO;
import org.example.apprrhh.analisisSentimiento.application.dto.AnalisisSentimientoRequest;
import org.example.apprrhh.analisisSentimiento.domain.AnalisisSentimiento;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface AnalisisSentimientoMapper {

    @Mapping(target = "idEmpleado", source = "empleado.idEmpleado")
    AnalisisSentimientoDTO toDTO(AnalisisSentimiento entity);

    @Mapping(target = "idSent", ignore = true)
    @Mapping(target = "empleado.idEmpleado", source = "idEmpleado")
    @Mapping(target = "ts", expression = "java(java.time.LocalDateTime.now())")
    AnalisisSentimiento toEntity(AnalisisSentimientoRequest request);
}