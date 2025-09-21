package org.example.apprrhh.empleadoGrupo.application.mapper;

import org.example.apprrhh.empleadoGrupo.application.dto.EmpleadoGrupoDTO;
import org.example.apprrhh.empleadoGrupo.application.dto.EmpleadoGrupoRequest;
import org.example.apprrhh.empleadoGrupo.domain.EmpleadoGrupo;
import org.example.apprrhh.empleadoGrupo.domain.EmpleadoGrupoId;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface EmpleadoGrupoMapper {

    @Mapping(target = "idEmpleadoGrupo", source = "request", qualifiedByName = "mapToId")
    @Mapping(target = "empleado.idEmpleado", source = "idEmpleado")
    @Mapping(target = "grupoPlanilla.idGrupoPlanilla", source = "idGrupo")
    EmpleadoGrupo toEntity(EmpleadoGrupoRequest request);

    @Mapping(target = "idEmpleado", source = "empleado.idEmpleado")
    @Mapping(target = "idGrupo", source = "grupoPlanilla.idGrupoPlanilla")
    EmpleadoGrupoDTO toDTO(EmpleadoGrupo entity);

    @Named("mapToId")
    default EmpleadoGrupoId mapToId(EmpleadoGrupoRequest request) {
        return new EmpleadoGrupoId(request.idEmpleado(), request.idGrupo());
    }
}