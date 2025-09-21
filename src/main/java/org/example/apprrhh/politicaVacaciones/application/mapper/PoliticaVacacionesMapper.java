package org.example.apprrhh.politicaVacaciones.application.mapper;

import org.example.apprrhh.politicaVacaciones.application.dto.PoliticaVacacionesDTO;
import org.example.apprrhh.politicaVacaciones.application.dto.PoliticaVacacionesRequest;
import org.example.apprrhh.politicaVacaciones.domain.PoliticaVacaciones;
import org.mapstruct.*;

@Mapper(componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface PoliticaVacacionesMapper {
    @Mapping(source = "idPoliticaVacacion", target = "idPoliticaVacacion")
    PoliticaVacacionesDTO toDto(PoliticaVacaciones politica);

    @Mapping(target = "idPoliticaVacacion", ignore = true)
    PoliticaVacaciones toEntity(PoliticaVacacionesRequest request);

    void updateEntityFromRequest(PoliticaVacacionesRequest request, @MappingTarget PoliticaVacaciones politica);
}