package org.example.apprrhh.nomina.application.mapper;

import org.example.apprrhh.nomina.application.dto.NominaDTO;
import org.example.apprrhh.nomina.application.dto.NominaRequest;
import org.example.apprrhh.nomina.domain.EstadoNomina;
import org.example.apprrhh.nomina.domain.Nomina;
import org.mapstruct.*;

@Mapper(componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.IGNORE,
imports = {EstadoNomina.class})
public interface NominaMapper {

    @Mapping(target = "idNomina", ignore = true)
    @Mapping(target = "grupoPlanilla.idGrupoPlanilla", source = "idGrupo")
    @Mapping(target = "tipoPago.idTipoPago", source = "idTipoPago")
    @Mapping(target = "flujoAprobacion.idFlujoAprobacion", source = "idFlujoAprobacion")
    @Mapping(target = "plantillaPlanilla.idPlantillaPlanilla", source = "idPlantillaPlanilla")
    @Mapping(target = "estado", ignore = true)
    Nomina toEntity(NominaRequest request);

    @Mapping(target = "idGrupo", source = "grupoPlanilla.idGrupoPlanilla")
    @Mapping(target = "idTipoPago", source = "tipoPago.idTipoPago")
    @Mapping(target = "idFlujoAprobacion", source = "flujoAprobacion.idFlujoAprobacion")
    @Mapping(target = "idPlantillaPlanilla", source = "plantillaPlanilla.idPlantillaPlanilla")
    NominaDTO toDTO(Nomina nomina);
}