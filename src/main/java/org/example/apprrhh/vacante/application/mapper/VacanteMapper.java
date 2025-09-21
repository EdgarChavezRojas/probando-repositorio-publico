package org.example.apprrhh.vacante.application.mapper;

import org.example.apprrhh.vacante.application.dto.VacanteDTO;
import org.example.apprrhh.vacante.application.dto.VacanteRequest;
import org.example.apprrhh.vacante.domain.Vacante;
import org.mapstruct.*;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface VacanteMapper {

    @Mapping(target = "idDepartamento", source = "departamento.idDepartamento")
    @Mapping(target = "idPuesto", source = "puesto.idPuesto")
    @Mapping(target = "estado", source = "estado")
    VacanteDTO toDTO(Vacante entity);

    @Mapping(target = "idVacante", ignore = true)
    @Mapping(target = "departamento.idDepartamento", source = "idDepartamento")
    @Mapping(target = "puesto.idPuesto", source = "idPuesto")
    @Mapping(target = "estado", expression = "java(org.example.apprrhh.vacante.domain.EstadoVacante.valueOf(request.estado()))")
    Vacante toEntity(VacanteRequest request);
}