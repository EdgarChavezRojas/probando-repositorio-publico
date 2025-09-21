package org.example.apprrhh.boletaDeduccion.application.mapper;

import org.example.apprrhh.boletaDeduccion.application.dto.BoletaDeduccionDTO;
import org.example.apprrhh.boletaDeduccion.application.dto.BoletaDeduccionRequest;
import org.example.apprrhh.boletaDeduccion.domain.BoletaDeduccion;
import org.mapstruct.*;
@Mapper(componentModel = "spring",
unmappedTargetPolicy = org.mapstruct.ReportingPolicy.IGNORE)
public interface BoletaDeduccionMapper {

    @Mapping(target = "idBoleta", source = "boletaPago.idBoletaPago")
    @Mapping(target = "idDeduccion", source = "deduccion.idDeduccion")
    BoletaDeduccionDTO toDTO(BoletaDeduccion entity);

    @Mapping(target = "idBoletaDeduccion.idBoleta", source = "request.idBoleta")
    @Mapping(target = "idBoletaDeduccion.idDeduccion", source = "request.idDeduccion")
    @Mapping(target = "boletaPago.idBoletaPago", source = "idBoleta")
    @Mapping(target = "deduccion.idDeduccion", source = "idDeduccion")
    BoletaDeduccion toEntity(BoletaDeduccionRequest request);
}
