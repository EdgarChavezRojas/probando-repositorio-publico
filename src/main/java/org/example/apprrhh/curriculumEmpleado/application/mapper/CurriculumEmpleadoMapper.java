package org.example.apprrhh.curriculumEmpleado.application.mapper;

import org.example.apprrhh.curriculumEmpleado.application.dto.CurriculumEmpleadoDTO;
import org.example.apprrhh.curriculumEmpleado.application.dto.CurriculumEmpleadoRequest;
import org.example.apprrhh.curriculumEmpleado.domain.CurriculumEmpleado;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface CurriculumEmpleadoMapper {

    @Mapping(target = "idEmpleado", source = "empleado.idEmpleado")
    @Mapping(target = "fileSizeBytes", source = "fileSizeBytes")
    @Mapping(target = "hashSha256", source = "hashSha256")
    CurriculumEmpleadoDTO toDTO(CurriculumEmpleado entity);

    @Mapping(target = "empleado.idEmpleado", source = "idEmpleado")
    @Mapping(target = "idCvEmp", ignore = true)
    @Mapping(target = "version", ignore = true)
    @Mapping(target = "activo", ignore = true)
    @Mapping(target = "fileSizeBytes", ignore = true)
    @Mapping(target = "hashSha256", ignore = true)
    CurriculumEmpleado toEntity(CurriculumEmpleadoRequest request);
}