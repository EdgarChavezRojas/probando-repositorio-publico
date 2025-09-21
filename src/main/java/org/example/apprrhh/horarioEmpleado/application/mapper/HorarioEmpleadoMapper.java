package org.example.apprrhh.horarioEmpleado.application.mapper;

import org.example.apprrhh.horarioEmpleado.application.dto.HorarioEmpleadoDTO;
import org.example.apprrhh.horarioEmpleado.application.dto.HorarioEmpleadoRequest;
import org.example.apprrhh.horarioEmpleado.domain.HorarioEmpleado;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface HorarioEmpleadoMapper {

    @Mapping(target = "idEmpleado", source = "empleado.idEmpleado")
    @Mapping(target = "idCal", source = "calendarioLaboral.idCalendario")
    @Mapping(target = "idRegla", source = "reglaAsistencia.idRegla")
    HorarioEmpleadoDTO toDTO(HorarioEmpleado entity);

    @Mapping(target = "idHorarioEmpleado", ignore = true)
    @Mapping(target = "empleado.idEmpleado", source = "idEmpleado")
    @Mapping(target = "calendarioLaboral.idCalendario", source = "idCal")
    @Mapping(target = "reglaAsistencia.idRegla", source = "idRegla")
    HorarioEmpleado toEntity(HorarioEmpleadoRequest request);
}