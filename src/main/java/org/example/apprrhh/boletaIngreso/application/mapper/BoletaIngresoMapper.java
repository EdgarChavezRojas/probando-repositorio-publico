package org.example.apprrhh.boletaIngreso.application.mapper;

import org.example.apprrhh.boletaIngreso.application.dto.BoletaIngresoDTO;
import org.example.apprrhh.boletaIngreso.application.dto.BoletaIngresoRequest;
import org.example.apprrhh.boletaIngreso.domain.BoletaIngreso;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring",
unmappedTargetPolicy = org.mapstruct.ReportingPolicy.IGNORE)
public interface BoletaIngresoMapper {

    @Mapping(target = "idBoleta", source = "idBoletaIngreso.boletaId")
    @Mapping(target = "idIngreso", source = "idBoletaIngreso.ingresoId")
    BoletaIngresoDTO toDTO(BoletaIngreso entity);

    @Mapping(target = "idBoletaIngreso.boletaId", source = "request.idBoleta")
    @Mapping(target = "idBoletaIngreso.ingresoId", source = "request.idIngreso")
    @Mapping(target = "boletaPago.idBoletaPago", source = "idBoleta")
    @Mapping(target = "ingresoEmpleado.idIngreso", source = "idIngreso")
    BoletaIngreso toEntity(BoletaIngresoRequest request);
}