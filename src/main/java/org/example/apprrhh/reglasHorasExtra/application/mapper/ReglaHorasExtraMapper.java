package org.example.apprrhh.reglasHorasExtra.application.mapper;

import org.example.apprrhh.reglasHorasExtra.application.dto.ReglaHorasExtraDTO;
import org.example.apprrhh.reglasHorasExtra.application.dto.ReglaHorasExtraRequest;
import org.example.apprrhh.reglasHorasExtra.domain.ReglaHorasExtra;
import org.mapstruct.*;

@Mapper(componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface ReglaHorasExtraMapper {

    ReglaHorasExtraDTO toDto(ReglaHorasExtra regla);

    @Mapping(target = "idHorasExtra", ignore = true)
    ReglaHorasExtra toEntity(ReglaHorasExtraRequest request);

    void updateEntityFromRequest(ReglaHorasExtraRequest request, @MappingTarget ReglaHorasExtra regla);
}