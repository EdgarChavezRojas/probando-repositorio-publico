package org.example.apprrhh.recomendacionCurso.application.mapper;

import org.example.apprrhh.recomendacionCurso.application.dto.RecomendacionCursoDTO;
import org.example.apprrhh.recomendacionCurso.application.dto.RecomendacionCursoRequest;
import org.example.apprrhh.recomendacionCurso.domain.RecomendacionCurso;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface RecomendacionCursoMapper {

    @Mapping(target = "idEmpleado", source = "empleado.idEmpleado")
    @Mapping(target = "idCurso", source = "curso.idCurso")
    @Mapping(target = "idModelo", source = "modeloIA.idModelo")
    RecomendacionCursoDTO toDTO(RecomendacionCurso entity);

    @Mapping(target = "idRec", ignore = true)
    @Mapping(target = "empleado.idEmpleado", source = "idEmpleado")
    @Mapping(target = "curso.idCurso", source = "idCurso")
    @Mapping(target = "modeloIA.idModelo", source = "idModelo")
    RecomendacionCurso toEntity(RecomendacionCursoRequest request);
}