package org.example.apprrhh.historialAntiguedadEmp.application.mapper;
import org.example.apprrhh.historialAntiguedadEmp.application.dto.HistorialAntiguedadEmpDTO;
import org.example.apprrhh.historialAntiguedadEmp.application.dto.HistorialAntiguedadEmpRequest;
import org.example.apprrhh.historialAntiguedadEmp.domain.HistorialAntiguedadEmp;
import org.mapstruct.*;

@Mapper(componentModel = "spring",
unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface HistorialAntiguedadEmpMapper {

    @Mapping(target = "idEmpleado", source = "empleado.idEmpleado")
    HistorialAntiguedadEmpDTO toDTO(HistorialAntiguedadEmp entity);

    @Mapping(target = "idHist", ignore = true)
    @Mapping(target = "empleado.idEmpleado", source = "idEmpleado")
    HistorialAntiguedadEmp toEntity(HistorialAntiguedadEmpRequest request);

    @Mapping(target = "empleado.idEmpleado", source = "idEmpleado")
    void updateFromRequest(HistorialAntiguedadEmpRequest request, @MappingTarget HistorialAntiguedadEmp entity);
}