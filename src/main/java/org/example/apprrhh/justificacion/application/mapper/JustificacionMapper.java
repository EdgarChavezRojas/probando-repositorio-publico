package org.example.apprrhh.justificacion.application.mapper;

import org.example.apprrhh.justificacion.application.dto.JustificacionDTO;
import org.example.apprrhh.justificacion.application.dto.JustificacionRequest;
import org.example.apprrhh.justificacion.domain.Justificacion;
import org.mapstruct.*;

@Mapper(componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface JustificacionMapper {

    @Mapping(target = "idEmpleado", source = "empleado.idEmpleado")
    @Mapping(target = "idMarc", source = "marcacion.idMarc")
    @Mapping(target = "idJornada", source = "jornada.idJornada")
    JustificacionDTO toDTO(Justificacion entity);

    @Mapping(target = "idJust", ignore = true)
    @Mapping(target = "empleado.idEmpleado", source = "idEmpleado")
    @Mapping(target = "marcacion.idMarc", source = "idMarc")
    @Mapping(target = "jornada.idJornada", source = "idJornada")
    @Mapping(target = "estado", expression = "java(EstadoJustificacion.PENDIENTE)")
    @Mapping(target = "tipo", expression = "java(TipoJustificacion.valueOf(request.tipo()))")
    Justificacion toEntity(JustificacionRequest request);
}