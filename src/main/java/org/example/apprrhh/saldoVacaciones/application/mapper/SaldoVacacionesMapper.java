package org.example.apprrhh.saldoVacaciones.application.mapper;

import org.example.apprrhh.saldoVacaciones.application.dto.SaldoVacacionesDTO;
import org.example.apprrhh.saldoVacaciones.application.dto.SaldoVacacionesRequest;
import org.example.apprrhh.saldoVacaciones.domain.SaldoVacaciones;
import org.mapstruct.*;

@Mapper(componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface SaldoVacacionesMapper {

    @Mapping(target = "idEmpleado", source = "empleado.idEmpleado")
    @Mapping(target = "idPolitica", source = "politica.idPoliticaVacacion")
    @Mapping(target = "diasSaldo", expression = "java(entity.getDiasSaldo())")
    SaldoVacacionesDTO toDTO(SaldoVacaciones entity);

    @Mapping(target = "idSaldoVacaciones", ignore = true)
    @Mapping(target = "empleado.idEmpleado", source = "idEmpleado")
    @Mapping(target = "politica.idPoliticaVacacion", source = "idPolitica")
    SaldoVacaciones toEntity(SaldoVacacionesRequest request);

    @Mapping(target = "empleado.idEmpleado", source = "idEmpleado")
    @Mapping(target = "politica.idPoliticaVacacion", source = "idPolitica")
    void updateFromRequest(SaldoVacacionesRequest request, @MappingTarget SaldoVacaciones entity);
}
