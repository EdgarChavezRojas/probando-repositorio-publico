package org.example.apprrhh.capacitacion.application.mapper;
import org.example.apprrhh.capacitacion.application.dto.CapacitacionDTO;
import org.example.apprrhh.capacitacion.application.dto.CapacitacionRequest;
import org.example.apprrhh.capacitacion.domain.Capacitacion;
import org.mapstruct.*;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface CapacitacionMapper {

    @Mapping(target = "idEmpleado", source = "empleado.idEmpleado")
    @Mapping(target = "nroDocEmpleado", source = "empleado.nroDoc")
    @Mapping(target = "idCurso", source = "curso.idCurso")
    @Mapping(target = "tituloCurso", source = "curso.titulo")
    CapacitacionDTO toDTO(Capacitacion entity);

    @Mapping(target = "idCapacitacion", ignore = true)
    @Mapping(target = "empleado.idEmpleado", source = "idEmpleado")
    @Mapping(target = "curso.idCurso", source = "idCurso")
    Capacitacion toEntity(CapacitacionRequest request);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateFromRequest(CapacitacionRequest request, @MappingTarget Capacitacion entity);
}
