package org.example.apprrhh.LogSistema.application.mapper;

import org.example.apprrhh.LogSistema.application.dto.LogSistemaDTO;
import org.example.apprrhh.LogSistema.application.dto.LogSistemaRequest;
import org.example.apprrhh.LogSistema.domain.LogSistema;
import org.mapstruct.*;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface LogSistemaMapper {

    @Mapping(target = "id", ignore = true)
    LogSistema toEntity(LogSistemaRequest request);
    @Mapping(source = "id", target = "id")
    LogSistemaDTO toDTO(LogSistema entity);
}

