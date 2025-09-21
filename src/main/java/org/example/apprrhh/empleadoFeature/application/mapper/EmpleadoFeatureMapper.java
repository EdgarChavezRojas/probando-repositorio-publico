package org.example.apprrhh.empleadoFeature.application.mapper;

import org.example.apprrhh.empleadoFeature.application.dto.EmpleadoFeatureDTO;
import org.example.apprrhh.empleadoFeature.application.dto.EmpleadoFeatureRequest;
import org.example.apprrhh.empleadoFeature.domain.EmpleadoFeature;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface EmpleadoFeatureMapper {

    @Mapping(target = "idEmpleado", source = "idEmpleadoFeature.idEmpleado")
    @Mapping(target = "idFeature", source = "idEmpleadoFeature.idFeature")
    EmpleadoFeatureDTO toDTO(EmpleadoFeature entity);

    @Mapping(target = "idEmpleadoFeature", expression = "java(new EmpleadoFeatureId(request.idEmpleado(), request.idFeature()))")
    @Mapping(target = "empleado.idEmpleado", source = "idEmpleado")
    @Mapping(target = "feature.idFeature", source = "idFeature")
    EmpleadoFeature toEntity(EmpleadoFeatureRequest request);
}