package org.example.apprrhh.boletaEgreso.application.mapper;

import org.example.apprrhh.boletaEgreso.application.dto.BoletaEgresoDTO;
import org.example.apprrhh.boletaEgreso.application.dto.BoletaEgresoRequest;
import org.example.apprrhh.boletaEgreso.domain.BoletaEgreso;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring",
        unmappedTargetPolicy = org.mapstruct.ReportingPolicy.IGNORE)
public interface BoletaEgresoMapper {

    @Mapping(target = "idBoleta", source = "boletaPago.idBoletaPago")
    @Mapping(target = "idEgreso", source = "egresoEmpleado.idEgreso")
    @Mapping(target = "nroDocumento", source = "egresoEmpleado.empleado.nroDoc")
    BoletaEgresoDTO toDTO(BoletaEgreso entity);

    @Mapping(target = "idBoletaEgreso.idBoleta", source = "idBoleta")
    @Mapping(target = "idBoletaEgreso.idEgreso", source = "idEgreso")
    @Mapping(target = "boletaPago.idBoletaPago", source = "idBoleta")
    @Mapping(target = "egresoEmpleado.idEgreso", source = "idEgreso")
    BoletaEgreso toEntity(BoletaEgresoRequest request);
}