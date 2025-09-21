package org.example.apprrhh.evaluacionDesempeno.application.mapper;

import org.example.apprrhh.evaluacionDesempeno.application.dto.EvaluacionDesempenoDTO;
import org.example.apprrhh.evaluacionDesempeno.application.dto.EvaluacionDesempenoRequest;
import org.example.apprrhh.evaluacionDesempeno.domain.EvaluacionDesempeno;
import org.mapstruct.*;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface EvaluacionDesempenoMapper {

    @Mapping(target = "idEmpleado", source = "empleado.idEmpleado")
    EvaluacionDesempenoDTO toDTO(EvaluacionDesempeno entity);

    @Mapping(target = "idEvaluacion", ignore = true)
    @Mapping(target = "empleado.idEmpleado", source = "idEmpleado")
    EvaluacionDesempeno toEntity(EvaluacionDesempenoRequest request);
    @Mapping(target = "empleado.idEmpleado", source = "idEmpleado")
    void updateFromRequest(EvaluacionDesempenoRequest request, @MappingTarget EvaluacionDesempeno entity);
}