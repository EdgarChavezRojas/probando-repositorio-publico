package org.example.apprrhh.jornadaDiaria.application.mapper;

import org.example.apprrhh.jornadaDiaria.application.dto.JornadaDiariaDTO;
import org.example.apprrhh.jornadaDiaria.application.dto.JornadaDiariaRequest;
import org.example.apprrhh.jornadaDiaria.domain.JornadaDiaria;
import org.mapstruct.*;
import org.example.apprrhh.jornadaDiaria.domain.EstadoJornada;
@Mapper(componentModel = "spring", imports = {EstadoJornada.class},
        unmappedTargetPolicy = ReportingPolicy.IGNORE
)
public interface JornadaDiariaMapper {

    @Mapping(target = "idEmpleado", source = "empleado.idEmpleado")
    JornadaDiariaDTO toDTO(JornadaDiaria entity);

    @Mapping(target = "idJornada", ignore = true)
    @Mapping(target = "empleado.idEmpleado", source = "idEmpleado")
    @Mapping(target = "estado", expression = "java(EstadoJornada.valueOf(request.estado()))")
    JornadaDiaria toEntity(JornadaDiariaRequest request);
}