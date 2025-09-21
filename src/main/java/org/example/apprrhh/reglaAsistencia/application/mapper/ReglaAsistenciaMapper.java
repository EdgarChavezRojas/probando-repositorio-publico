package org.example.apprrhh.reglaAsistencia.application.mapper;

import org.example.apprrhh.reglaAsistencia.application.dto.ReglaAsistenciaDTO;
import org.example.apprrhh.reglaAsistencia.application.dto.ReglaAsistenciaRequest;
import org.example.apprrhh.reglaAsistencia.domain.ReglaAsistencia;
import org.mapstruct.*;

@Mapper(componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface ReglaAsistenciaMapper {

    ReglaAsistencia toEntity(ReglaAsistenciaRequest request);

    ReglaAsistenciaDTO toDto(ReglaAsistencia entity);
}