package org.example.apprrhh.solicitudVacaciones.application.mapper;

import org.example.apprrhh.solicitudVacaciones.application.dto.SolicitudVacacionesDTO;
import org.example.apprrhh.solicitudVacaciones.application.dto.SolicitudVacacionesRequest;
import org.example.apprrhh.solicitudVacaciones.domain.EstadoSolicitudVacaciones;
import org.example.apprrhh.solicitudVacaciones.domain.SolicitudVacaciones;
import org.mapstruct.*;

@Mapper(componentModel = "spring", imports = {EstadoSolicitudVacaciones.class},
        unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface SolicitudVacacionesMapper {

    @Mapping(target = "idEmpleado", source = "empleado.idEmpleado")
    SolicitudVacacionesDTO toDTO(SolicitudVacaciones entity);

    @Mapping(target = "idSolicitud", ignore = true)
    @Mapping(target = "empleado.idEmpleado", source = "idEmpleado")
    @Mapping(target = "diasHabiles", ignore = true) // se calcula en service
    @Mapping(target = "ts", expression = "java(java.time.LocalDateTime.now())")
    @Mapping(target = "estado", expression = "java(EstadoSolicitudVacaciones.valueOf(request.estado().toUpperCase()))")
    SolicitudVacaciones toEntity(SolicitudVacacionesRequest request);

    @Mapping(target = "empleado.idEmpleado", source = "idEmpleado")
    @Mapping(target = "diasHabiles", ignore = true)
    @Mapping(target = "estado", expression = "java(EstadoSolicitudVacaciones.valueOf(request.estado().toUpperCase()))")
    void updateFromRequest(SolicitudVacacionesRequest request, @MappingTarget SolicitudVacaciones entity);
}