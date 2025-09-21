package org.example.apprrhh.cv.application.mapper;

import org.example.apprrhh.cv.application.dto.CvDTO;
import org.example.apprrhh.cv.application.dto.CvRequest;
import org.example.apprrhh.cv.domain.Cv;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface CvMapper {

    @Mapping(target = "idCv", source = "idCv")
    @Mapping(target = "idCandidato", source = "candidato.idCandidato")
    @Mapping(target = "nombreArchivo", ignore = true)
    @Mapping(target = "contenidoPdfBase64", ignore = true)
    CvDTO toDTO(Cv cv);

    @Mapping(target = "idCv", ignore = true)
    @Mapping(target = "candidato.idCandidato", source = "idCandidato")
    @Mapping(target = "textoExtraido", ignore = true)
    @Mapping(target = "fechaCarga", ignore = true)
    @Mapping(target = "version", ignore = true)
    @Mapping(target = "activo", ignore = true)
    @Mapping(target = "fileSizeBytes", ignore = true)
    @Mapping(target = "hashSha256", ignore = true)
    @Mapping(target = "embeddings", ignore = true)
    Cv toEntity(CvRequest request);
}