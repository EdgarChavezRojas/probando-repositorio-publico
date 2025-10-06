package org.example.apprrhh.contrato.application.mapper;

import org.example.apprrhh.contrato.application.dto.ContratoDTO;
import org.example.apprrhh.contrato.application.dto.ContratoRequest;
import org.example.apprrhh.contrato.domain.Contrato;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface ContratoMapper {


    @Mapping(target = "idContrato", ignore = true)
    @Mapping(target = "empleado.idEmpleado", source= "idEmpleado")
    @Mapping(target = "tipoContrato.idTipoContrato", source = "idTipoContrato")
    @Mapping(target = "estado", ignore = true)
    @Mapping(target = "pdfContrato", source = "pdfContrato")
    Contrato toEntity(ContratoRequest request);


    @Mapping(target = "idEmpleado", source = "empleado.idEmpleado")
    @Mapping(target = "idTipoContrato", source = "tipoContrato.idTipoContrato")
    @Mapping(target = "pdfContrato", source = "pdfContrato")
    ContratoDTO toDTO(Contrato contrato);
}