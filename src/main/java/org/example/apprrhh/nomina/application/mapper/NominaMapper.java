package org.example.apprrhh.nomina.application.mapper;

import org.example.apprrhh.nomina.application.dto.NominaDTO;
import org.example.apprrhh.nomina.application.dto.NominaRequest;
import org.example.apprrhh.nomina.domain.EstadoNomina;
import org.example.apprrhh.nomina.domain.Nomina;
import org.mapstruct.*;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE, imports = { EstadoNomina.class })
public interface NominaMapper {

    @Mapping(target = "idNomina", ignore = true)
    @Mapping(target = "grupoPlanilla", ignore = true) // Se establece manualmente en el servicio
    @Mapping(target = "tipoPago", ignore = true) // Se establece manualmente en el servicio
    @Mapping(target = "flujoAprobacion", ignore = true) // Se establece manualmente en el servicio
    @Mapping(target = "plantillaPlanilla", ignore = true) // Se establece manualmente en el servicio
    @Mapping(target = "estado", ignore = true) // Se establece manualmente en el servicio
    @Mapping(target = "boletasPago", ignore = true) // Se inicializa automáticamente
    Nomina toEntity(NominaRequest request);

    @Mapping(target = "idGrupo", source = "grupoPlanilla.idGrupoPlanilla")
    @Mapping(target = "idTipoPago", source = "tipoPago.idTipoPago")
    @Mapping(target = "idFlujoAprobacion", source = "flujoAprobacion.idFlujoAprobacion")
    @Mapping(target = "idPlantillaPlanilla", source = "plantillaPlanilla.idPlantillaPlanilla")
    NominaDTO toDTO(Nomina nomina);
}