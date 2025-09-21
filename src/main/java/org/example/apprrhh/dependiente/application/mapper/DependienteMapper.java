package org.example.apprrhh.dependiente.application.mapper;

import org.example.apprrhh.dependiente.application.dto.DependienteDTO;
import org.example.apprrhh.dependiente.application.dto.DependienteRequest;
import org.example.apprrhh.dependiente.domain.Dependiente;
import org.mapstruct.*;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface DependienteMapper {

    @Mapping(target = "idEmpleado", source = "empleado.idEmpleado")
    @Mapping(target = "idTipoDep", source = "tipoDependiente.idTipoDep")
    DependienteDTO toDTO(Dependiente entity);

    @Mapping(target = "idDependiente", ignore = true)
    @Mapping(target = "empleado.idEmpleado", source = "idEmpleado")
    @Mapping(target = "tipoDependiente.idTipoDep", source = "idTipoDep")
    Dependiente toEntity(DependienteRequest request);

    @Mapping(target = "empleado.idEmpleado", source = "idEmpleado")
    @Mapping(target = "tipoDependiente.idTipoDep", source = "idTipoDep")
    void updateFromRequest(DependienteRequest request, @MappingTarget Dependiente entity);
}