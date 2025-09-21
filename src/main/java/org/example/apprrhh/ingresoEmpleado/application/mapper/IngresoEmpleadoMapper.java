package org.example.apprrhh.ingresoEmpleado.application.mapper;

import org.example.apprrhh.ingresoEmpleado.application.dto.IngresoEmpleadoDTO;
import org.example.apprrhh.ingresoEmpleado.application.dto.IngresoEmpleadoRequest;
import org.example.apprrhh.ingresoEmpleado.domain.EstadoIngreso;
import org.example.apprrhh.ingresoEmpleado.domain.IngresoEmpleado;
import org.mapstruct.*;

@Mapper(componentModel = "spring",
        imports = {EstadoIngreso.class},
        unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface IngresoEmpleadoMapper {


    @Mapping(target = "idEmpleado", source = "empleado.idEmpleado")
    @Mapping(target = "idTipoIng", source = "tipoIngreso.idTipoIng")
    @Mapping(target = "estado", source = "estado")
    @Mapping(target = "aprobadoPor", source = "aprobadoPor.idUsuario")
    IngresoEmpleadoDTO toDTO(IngresoEmpleado entity);


    @Mapping(target = "idIngreso", ignore = true)
    @Mapping(target = "empleado.idEmpleado", source = "idEmpleado")
    @Mapping(target = "tipoIngreso.idTipoIng", source = "idTipoIng")
    @Mapping(target = "aprobadoPor", ignore = true)
    @Mapping(target = "estado", ignore = true)
    @Mapping(target = "boletas", ignore = true)
    IngresoEmpleado toEntity(IngresoEmpleadoRequest request);


    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "empleado.idEmpleado", source = "idEmpleado")
    @Mapping(target = "tipoIngreso.idTipoIng", source = "idTipoIng")
    @Mapping(target = "estado", ignore = true)
    @Mapping(target = "aprobadoPor", ignore = true)
    @Mapping(target = "boletas", ignore = true)
    void updateFromRequest(IngresoEmpleadoRequest request, @MappingTarget IngresoEmpleado entity);
}