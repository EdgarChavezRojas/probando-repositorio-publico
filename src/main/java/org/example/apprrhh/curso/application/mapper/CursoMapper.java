package org.example.apprrhh.curso.application.mapper;

import org.example.apprrhh.curso.application.dto.CursoDTO;
import org.example.apprrhh.curso.application.dto.CursoRequest;
import org.example.apprrhh.curso.domain.Curso;
import org.mapstruct.*;

@Mapper(componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface CursoMapper {

    CursoDTO toDto(Curso curso);

    @Mapping(target = "idCurso", ignore = true)
    Curso toEntity(CursoRequest request);

    void updateEntityFromRequest(CursoRequest request, @MappingTarget Curso curso);
}