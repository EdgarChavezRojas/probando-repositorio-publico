package org.example.apprrhh.nominaAprobacion.application.mapper;

import org.example.apprrhh.nominaAprobacion.application.dto.NominaAprobacionDTO;
import org.example.apprrhh.nominaAprobacion.application.dto.NominaAprobacionRequest;
import org.example.apprrhh.nominaAprobacion.application.dto.NominaAprobacionUpdateRequest;
import org.example.apprrhh.nominaAprobacion.domain.NominaAprobacion;
import org.example.apprrhh.nominaAprobacion.domain.Decision;
import org.mapstruct.*;

@Mapper(componentModel = "spring",imports = {Decision.class},
        unmappedTargetPolicy = ReportingPolicy.IGNORE
        )
public interface NominaAprobacionMapper {

    @Mapping(target = "idNomina", source = "nomina.idNomina")
    @Mapping(target = "idPaso", source = "paso.idPaso")
    @Mapping(target = "idUsuario", source = "usuario.idUsuario")
    @Mapping(target = "decision", source = "decision")
    NominaAprobacionDTO toDTO(NominaAprobacion entity);

    @Mapping(target = "idAprob", ignore = true)
    @Mapping(target = "nomina.idNomina", source = "idNomina")
    @Mapping(target = "paso.idPaso", source = "idPaso")
    @Mapping(target = "usuario.idUsuario", source = "idUsuario")
    @Mapping(target = "decision", expression = "java(Decision.valueOf(request.decision().toUpperCase()))")
    @Mapping(target = "fecha", expression = "java(java.time.LocalDateTime.now())")
    NominaAprobacion toEntity(NominaAprobacionRequest request);

    @Mapping(target = "decision", expression = "java(Decision.valueOf(update.decision().toUpperCase()))")
    @Mapping(target = "comentario", source = "update.comentario")
    void updateFromRequest(NominaAprobacionUpdateRequest update, @MappingTarget NominaAprobacion entity);
}