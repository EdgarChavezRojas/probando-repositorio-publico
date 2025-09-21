package org.example.apprrhh.excepcionHorario.application.mapper;

import org.example.apprrhh.excepcionHorario.application.dto.ExcepcionHorarioDTO;
import org.example.apprrhh.excepcionHorario.application.dto.ExcepcionHorarioRequest;
import org.example.apprrhh.excepcionHorario.domain.ExcepcionHorario;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface ExcepcionHorarioMapper {

    @Mapping(target = "idEmpleado", source = "empleado.idEmpleado")
    ExcepcionHorarioDTO toDTO(ExcepcionHorario entity);

    @Mapping(target = "idExcepcionHorario", ignore = true)
    @Mapping(target = "empleado.idEmpleado", source = "idEmpleado")
    ExcepcionHorario toEntity(ExcepcionHorarioRequest request);
}