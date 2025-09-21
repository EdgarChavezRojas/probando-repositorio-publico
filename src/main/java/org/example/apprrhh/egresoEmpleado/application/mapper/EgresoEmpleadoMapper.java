package org.example.apprrhh.egresoEmpleado.application.mapper;

import org.example.apprrhh.egresoEmpleado.application.dto.EgresoEmpleadoDTO;
import org.example.apprrhh.egresoEmpleado.application.dto.EgresoEmpleadoRequest;
import org.example.apprrhh.egresoEmpleado.domain.EgresoEmpleado;
import org.example.apprrhh.egresoEmpleado.domain.EstadoEgreso;
import org.mapstruct.*;

@Mapper(componentModel = "spring",
unmappedTargetPolicy = org.mapstruct.ReportingPolicy.IGNORE,
imports = {EstadoEgreso.class})
public interface EgresoEmpleadoMapper {

    @Mapping(target = "idEmpleado", source = "empleado.idEmpleado")
    @Mapping(target = "idTipoEgreso", source = "tipoEgreso.idTipoEg")
    @Mapping(target = "estado", source = "estado")
    EgresoEmpleadoDTO toDTO(EgresoEmpleado entity);

    @Mapping(target = "idEgreso", ignore = true)
    @Mapping(target = "empleado.idEmpleado", source = "idEmpleado")
    @Mapping(target = "tipoEgreso.idTipoEg", source = "idTipoEgreso")
    @Mapping(target = "estado", expression = "java(EstadoEgreso.valueOf(request.estado().toUpperCase()))")
    EgresoEmpleado toEntity(EgresoEmpleadoRequest request);

    @Mapping(target = "empleado.idEmpleado", source = "idEmpleado")
    @Mapping(target = "tipoEgreso.idTipoEg", source = "idTipoEgreso")
    @Mapping(target = "estado", expression = "java(EstadoEgreso.valueOf(request.estado().toUpperCase()))")
    void updateFromRequest(EgresoEmpleadoRequest request, @MappingTarget EgresoEmpleado entity);
}