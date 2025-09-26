package org.example.apprrhh.asientoContable.application.mapper;

import org.apache.commons.compress.utils.ArchiveUtils;
import org.example.apprrhh.asientoContable.application.dto.AsientoContableDTO;
import org.example.apprrhh.asientoContable.application.dto.AsientoContableRequest;
import org.example.apprrhh.asientoContable.domain.AsientoContable;
import org.mapstruct.*;

@Mapper(componentModel = "spring",
unmappedTargetPolicy = ReportingPolicy.IGNORE,
imports = {org.apache.commons.compress.utils.ArchiveUtils.class})
public interface AsientoContableMapper {

    @Mapping(target = "idComprobante", source = "comprobante.idComprobante")
    @Mapping(target = "glosa", expression = "java(org.apache.commons.compress.utils.ArchiveUtils.sanitize(entity.getGlosa()))")
    AsientoContableDTO toDTO(AsientoContable entity);

    @Mapping(target = "idAsientoContable", ignore = true)
    @Mapping(target = "comprobante.idComprobante", source = "idComprobante")
    AsientoContable toEntity(AsientoContableRequest request);

    @Mapping(target = "comprobante.idComprobante", source = "idComprobante")
    void updateFromRequest(AsientoContableRequest request, @MappingTarget AsientoContable entity);

}