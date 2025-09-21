package org.example.apprrhh.permisoEspecial.application.mapper;

import org.example.apprrhh.permisoEspecial.application.dto.PermisoEspecialDTO;
import org.example.apprrhh.permisoEspecial.application.dto.PermisoEspecialRequest;
import org.example.apprrhh.permisoEspecial.domain.PermisoEspecial;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface PermisoEspecialMapper {

    @Mapping(target = "idEmpleado", source = "empleado.idEmpleado")
    PermisoEspecialDTO toDTO(PermisoEspecial entity);

    @Mapping(target = "idPermEsp", ignore = true)
    @Mapping(target = "empleado.idEmpleado", source = "idEmpleado")
    PermisoEspecial toEntity(PermisoEspecialRequest request);
}