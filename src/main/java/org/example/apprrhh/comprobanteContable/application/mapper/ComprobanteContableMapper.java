package org.example.apprrhh.comprobanteContable.application.mapper;

import org.example.apprrhh.comprobanteContable.application.dto.ComprobanteContableDTO;
import org.example.apprrhh.comprobanteContable.application.dto.ComprobanteContableRequest;
import org.example.apprrhh.comprobanteContable.domain.ComprobanteContable;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface ComprobanteContableMapper {

    @Mapping(target = "idNomina", source = "nomina.idNomina")
    @Mapping(target = "reversaDe", source = "reversaDe.idComprobante")
    ComprobanteContableDTO toDTO(ComprobanteContable entity);

    @Mapping(target = "idComprobante", ignore = true)
    @Mapping(target = "nomina.idNomina", source = "idNomina")
    @Mapping(target = "reversaDe", ignore = true)
    @Mapping(target = "estado", expression = "java(EstadoComprobante.valueOf(request.estado().toUpperCase()))")
    ComprobanteContable toEntity(ComprobanteContableRequest request);

    @Mapping(target = "nomina.idNomina", source = "idNomina")
    @Mapping(target = "reversaDe", ignore = true)
    @Mapping(target = "estado", expression = "java(EstadoComprobante.valueOf(request.estado().toUpperCase()))")
    void updateFromRequest(ComprobanteContableRequest request, @MappingTarget ComprobanteContable entity);
}