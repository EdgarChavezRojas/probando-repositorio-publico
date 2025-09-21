package org.example.apprrhh.procesoSeleccion.application.mapper;

import org.example.apprrhh.procesoSeleccion.application.dto.ProcesoSeleccionDTO;
import org.example.apprrhh.procesoSeleccion.application.dto.ProcesoSeleccionRequest;
import org.example.apprrhh.procesoSeleccion.domain.ProcesoSeleccion;
import org.mapstruct.*;

@Mapper(
        componentModel = "spring",
        imports = org.example.apprrhh.procesoSeleccion.domain.EstadoProceso.class
)
public interface ProcesoSeleccionMapper {

    @Mapping(target = "idVacante",  source = "vacante.idVacante")
    @Mapping(target = "idCandidato", source = "candidato.idCandidato")
    ProcesoSeleccionDTO toDTO(ProcesoSeleccion entity);

    @Mapping(target = "idProceso", ignore = true)
    @Mapping(target = "vacante.idVacante", source = "idVacante")
    @Mapping(target = "candidato.idCandidato", source = "idCandidato")
    @Mapping(target = "estado", expression = "java(EstadoProceso.valueOf(request.estado().toUpperCase()))")
    ProcesoSeleccion toEntity(ProcesoSeleccionRequest request);
}