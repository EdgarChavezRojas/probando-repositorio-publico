package org.example.apprrhh.departamento.application.mapper;

import org.example.apprrhh.departamento.application.dto.DepartamentoDTO;
import org.example.apprrhh.departamento.application.dto.DepartamentoRequest;
import org.example.apprrhh.departamento.domain.Departamento;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface DepartamentoMapper {
    @Mapping(target = "idJefe", source = "jefe.idEmpleado")
    DepartamentoDTO toDto(Departamento departamento);

    @Mapping(target = "idDepartamento", ignore = true)
    @Mapping(target = "jefe.idEmpleado", source = "idJefe")
    @Mapping(target = "empleados", ignore = true)
    Departamento toEntity(DepartamentoRequest request);
}