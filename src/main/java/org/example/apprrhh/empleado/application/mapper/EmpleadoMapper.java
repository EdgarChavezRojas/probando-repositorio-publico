package org.example.apprrhh.empleado.application.mapper;

import org.example.apprrhh.empleado.application.dto.EmpleadoDTO;
import org.example.apprrhh.empleado.application.dto.EmpleadoRequest;
import org.example.apprrhh.empleado.domain.Empleado;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface EmpleadoMapper {
    @Mapping(target = "idSucursal", source = "sucursal.idSucursal")
    @Mapping(target = "idDepartamento", source = "departamento.idDepartamento")
    @Mapping(target = "idPuesto", source = "puesto.idPuesto")
    EmpleadoDTO toDto(Empleado empleado);

    @Mapping(target = "idEmpleado", ignore = true)
    @Mapping(target = "sucursal.idSucursal", source = "idSucursal")
    @Mapping(target = "departamento.idDepartamento", source = "idDepartamento")
    @Mapping(target = "puesto.idPuesto", source = "idPuesto")
    @Mapping(target = "departamentoJefatura", ignore = true)
    Empleado toEntity(EmpleadoRequest request);
}