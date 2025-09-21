package org.example.apprrhh.anticipoSueldo.application.mapper;

import org.example.apprrhh.anticipoSueldo.application.dto.AnticipoSueldoDTO;
import org.example.apprrhh.anticipoSueldo.application.dto.AnticipoSueldoRequest;
import org.example.apprrhh.anticipoSueldo.domain.AnticipoSueldo;
import org.example.apprrhh.anticipoSueldo.domain.EstadoAnticipo;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE,
imports = {EstadoAnticipo.class})
public interface AnticipoSueldoMapper {

    @Mapping(target = "idEmpleado", source = "empleado.idEmpleado")
    @Mapping(target = "nroDoc", source = "empleado.nroDoc")
    AnticipoSueldoDTO toDTO(AnticipoSueldo entity);

    @Mapping(target = "idAnticipo", ignore = true)
    @Mapping(target = "empleado.idEmpleado", source = "idEmpleado")
    @Mapping(target = "fechaSolicitud", expression = "java(LocalDate.now())")
    @Mapping(target = "estadoAprobacion", expression = "java(EstadoAnticipo.PENDIENTE)")
    AnticipoSueldo toEntity(AnticipoSueldoRequest request);
}