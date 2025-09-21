package org.example.apprrhh.empleadoBeneficio.application.mapper;

import org.example.apprrhh.empleadoBeneficio.application.dto.EmpleadoBeneficioDTO;
import org.example.apprrhh.empleadoBeneficio.application.dto.EmpleadoBeneficioRequest;
import org.example.apprrhh.empleadoBeneficio.domain.EmpleadoBeneficio;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface EmpleadoBeneficioMapper {

    @Mapping(target = "idEmpleado", source = "empleado.idEmpleado")
    @Mapping(target = "idBeneficio", source = "beneficio.idBeneficio")
    EmpleadoBeneficioDTO toDTO(EmpleadoBeneficio entity);

    @Mapping(target = "idEmpleadoBeneficio.idEmpleado", source = "request.idEmpleado")
    @Mapping(target = "idEmpleadoBeneficio.idBeneficio", source = "request.idBeneficio")
    @Mapping(target = "empleado.idEmpleado", source = "idEmpleado")
    @Mapping(target = "beneficio.idBeneficio", source = "idBeneficio")
    EmpleadoBeneficio toEntity(EmpleadoBeneficioRequest request);
}
