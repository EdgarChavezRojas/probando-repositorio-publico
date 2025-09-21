package org.example.apprrhh.feature.application.mapper;

import org.example.apprrhh.feature.application.dto.FeatureDTO;
import org.example.apprrhh.feature.application.dto.FeatureRequest;
import org.example.apprrhh.feature.domain.Feature;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring", unmappedTargetPolicy = org.mapstruct.ReportingPolicy.IGNORE)
public interface FeatureMapper {
    Feature toEntity(FeatureRequest request);
    FeatureDTO toDto(Feature feature);
}