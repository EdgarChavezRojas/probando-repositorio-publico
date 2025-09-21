package org.example.apprrhh.pagoPersonal.application.mapper;

import org.example.apprrhh.pagoPersonal.application.dto.PagoPersonalDTO;
import org.example.apprrhh.pagoPersonal.application.dto.PagoPersonalRequest;
import org.example.apprrhh.pagoPersonal.domain.PagoPersonal;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;
import org.example.apprrhh.pagoPersonal.domain.MetodoPago;
import org.example.apprrhh.pagoPersonal.domain.EstadoPago;
@Mapper(componentModel = "spring",imports = {MetodoPago.class, EstadoPago.class},
        unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface PagoPersonalMapper {

    @Mapping(target = "idEmpleado", source = "empleado.idEmpleado")
    @Mapping(target = "idNomina", source = "nomina.idNomina")
    @Mapping(target = "metodoPago", source = "metodoPago")
    @Mapping(target = "estado", source = "estado")
    PagoPersonalDTO toDTO(PagoPersonal entity);

    @Mapping(target = "idPago", ignore = true)
    @Mapping(target = "empleado.idEmpleado", source = "idEmpleado")
    @Mapping(target = "nomina.idNomina", source = "idNomina")
    @Mapping(target = "metodoPago", expression = "java(MetodoPago.valueOf(request.metodoPago().toUpperCase()))")
    @Mapping(target = "estado", expression = "java(EstadoPago.valueOf(request.estado().toUpperCase()))")
    PagoPersonal toEntity(PagoPersonalRequest request);

    @Mapping(target = "empleado.idEmpleado", source = "idEmpleado")
    @Mapping(target = "nomina.idNomina", source = "idNomina")
    @Mapping(target = "metodoPago", expression = "java(MetodoPago.valueOf(request.metodoPago().toUpperCase()))")
    @Mapping(target = "estado", expression = "java(EstadoPago.valueOf(request.estado().toUpperCase()))")
    void updateFromRequest(PagoPersonalRequest request, @MappingTarget PagoPersonal entity);
}