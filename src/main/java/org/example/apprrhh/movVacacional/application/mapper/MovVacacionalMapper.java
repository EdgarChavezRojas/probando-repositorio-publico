package org.example.apprrhh.movVacacional.application.mapper;

import org.example.apprrhh.movVacacional.application.dto.MovVacacionalDTO;
import org.example.apprrhh.movVacacional.application.dto.MovVacacionalRequest;
import org.example.apprrhh.movVacacional.domain.MovVacacional;
import org.mapstruct.*;
import org.example.apprrhh.movVacacional.domain.OrigenMovimiento;
import org.example.apprrhh.movVacacional.domain.TipoMovimiento;

@Mapper(componentModel = "spring",imports = {TipoMovimiento.class, OrigenMovimiento.class},
        unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface MovVacacionalMapper {

    @Mapping(target = "idEmpleado", source = "empleado.idEmpleado")
    @Mapping(target = "idPolitica", source = "politica.idPoliticaVacacion")
    @Mapping(target = "tipo", source = "tipo")
    @Mapping(target = "origen", source = "origen")
    MovVacacionalDTO toDTO(MovVacacional entity);

    @Mapping(target = "idMov", ignore = true)
    @Mapping(target = "empleado.idEmpleado",source = "idEmpleado")
    @Mapping(target = "politica.idPoliticaVacacion", source = "idPolitica")
    @Mapping(target = "tipo", expression = "java(TipoMovimiento.valueOf(request.tipo().toUpperCase()))")
    @Mapping(target = "origen", expression = "java(OrigenMovimiento.valueOf(request.origen().toUpperCase()))")
    MovVacacional toEntity(MovVacacionalRequest request);

    @Mapping(target = "empleado.idEmpleado", source = "idEmpleado")
    @Mapping(target = "politica.idPoliticaVacacion", source = "idPolitica")
    @Mapping(target = "tipo", expression = "java(TipoMovimiento.valueOf(request.tipo().toUpperCase()))")
    @Mapping(target = "origen", expression = "java(OrigenMovimiento.valueOf(request.origen().toUpperCase()))")
    void updateFromRequest(MovVacacionalRequest request, @MappingTarget MovVacacional entity);
}