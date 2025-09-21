package org.example.apprrhh.solicitud.application.mapper;

import org.example.apprrhh.solicitud.application.dto.SolicitudDTO;
import org.example.apprrhh.solicitud.application.dto.SolicitudRequest;
import org.example.apprrhh.solicitud.domain.Solicitud;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface SolicitudMapper {

    @Mapping(target = "idEmpleado", source = "empleado.idEmpleado")
    SolicitudDTO toDTO(Solicitud entity);

    @Mapping(target = "idSolicitud", ignore = true)
    @Mapping(target = "empleado.idEmpleado", source = "idEmpleado")
    @Mapping(target = "estado", expression = "java(EstadoSolicitud.PENDIENTE)")
    Solicitud toEntity(SolicitudRequest request);

    void updateFromRequest(SolicitudRequest request, @MappingTarget Solicitud entity);
}