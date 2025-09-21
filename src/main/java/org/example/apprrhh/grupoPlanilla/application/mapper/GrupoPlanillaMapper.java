package org.example.apprrhh.grupoPlanilla.application.mapper;

import org.example.apprrhh.empleadoGrupo.application.dto.EmpleadoGrupoDTO;
import org.example.apprrhh.empleadoGrupo.domain.EmpleadoGrupo;
import org.example.apprrhh.grupoPlanilla.application.dto.GrupoPlanillaDTO;
import org.example.apprrhh.grupoPlanilla.application.dto.GrupoPlanillaRequest;
import org.example.apprrhh.grupoPlanilla.domain.GrupoPlanilla;
import org.mapstruct.*;

import java.util.List;
import java.util.stream.Collectors;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface GrupoPlanillaMapper {

    @Mapping(target = "idGrupoPlanilla", ignore = true)
    @Mapping(target = "sucursal.idSucursal", source = "idSucursal")
    @Mapping(target = "empleadoGrupos", ignore = true)
    GrupoPlanilla toEntity(GrupoPlanillaRequest request);


    @Mapping(target = "idGrupo", source = "idGrupoPlanilla")
    @Mapping(target = "idSucursal", source = "sucursal.idSucursal")
    @Mapping(target = "empleadoGrupos", source = "empleadoGrupos", qualifiedByName = "empleadoGruposToDtos")
    GrupoPlanillaDTO toDTO(GrupoPlanilla entity);

    @Named("empleadoGruposToDtos")
    static List<EmpleadoGrupoDTO> empleadoGruposToDtos(List<EmpleadoGrupo> empleadoGrupos) {
        if (empleadoGrupos == null) return List.of();
        return empleadoGrupos.stream()
            .map(eg -> new EmpleadoGrupoDTO(
                eg.getEmpleado().getIdEmpleado(),
                eg.getGrupoPlanilla().getIdGrupoPlanilla(),
                eg.getVigenteDesde(),
                eg.getVigenteHasta()
            )).collect(Collectors.toList());
    }
}