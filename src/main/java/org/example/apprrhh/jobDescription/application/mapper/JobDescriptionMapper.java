package org.example.apprrhh.jobDescription.application.mapper;

import org.example.apprrhh.jobDescription.application.dto.JobDescriptionDTO;
import org.example.apprrhh.jobDescription.application.dto.JobDescriptionRequest;
import org.example.apprrhh.jobDescription.domain.JobDescription;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface JobDescriptionMapper {

    @Mapping(target = "idVacante", source = "vacante.idVacante")
    @Mapping(target = "texto", source = "texto")
    @Mapping(target = "fecha", source = "fecha")
    JobDescriptionDTO toDTO(JobDescription entity);

    @Mapping(target = "idJobDescription", ignore = true)
    @Mapping(target = "vacante.idVacante", source = "idVacante")
    @Mapping(target = "texto", source = "texto")
    @Mapping(target = "fecha", expression = "java(java.time.LocalDate.now())")
    JobDescription toEntity(JobDescriptionRequest request);
}