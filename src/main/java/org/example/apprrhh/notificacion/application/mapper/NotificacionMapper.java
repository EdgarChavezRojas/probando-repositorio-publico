package org.example.apprrhh.notificacion.application.mapper;

import org.example.apprrhh.notificacion.application.dto.NotificacionDTO;
import org.example.apprrhh.notificacion.domain.Notificacion;
import org.mapstruct.*;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface NotificacionMapper {

    @Mapping(target = "idEmpleado", source = "empleado.idEmpleado")
    NotificacionDTO toDTO(Notificacion entity);
}