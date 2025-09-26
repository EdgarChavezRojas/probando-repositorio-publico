package org.example.apprrhh.calendarioLaboral.application.mapper;

import org.example.apprrhh.calendarioLaboral.application.dto.CalendarioLaboralDTO;
import org.example.apprrhh.calendarioLaboral.application.dto.CalendarioLaboralRequest;
import org.example.apprrhh.calendarioLaboral.domain.CalendarioLaboral;
import org.mapstruct.*;

@Mapper(componentModel = "spring",  unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface CalendarioLaboralMapper {

    CalendarioLaboral toEntity(CalendarioLaboralRequest request);
    @Mapping(target = "idCal", source = "idCalendario")
    CalendarioLaboralDTO toDTO(CalendarioLaboral entity);

}