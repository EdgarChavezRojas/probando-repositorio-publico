package org.example.apprrhh.candidato.application.mapper;

import org.example.apprrhh.candidato.application.dto.CandidatoDTO;
import org.example.apprrhh.candidato.application.dto.CandidatoRequest;
import org.example.apprrhh.candidato.domain.Candidato;
import org.mapstruct.*;

@Mapper(componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface CandidatoMapper {
    @Mapping(source = "idCandidato", target = "idCandidato")
    CandidatoDTO toDto(Candidato candidato);

    @Mapping(target = "idCandidato", ignore = true)
    Candidato toEntity(CandidatoRequest request);

    void updateEntityFromRequest(CandidatoRequest request, @MappingTarget Candidato candidato);
}