package org.example.apprrhh.boletaPago.application.mapper;

import org.example.apprrhh.boletaPago.application.dto.BoletaPagoDTO;
import org.example.apprrhh.boletaPago.application.dto.BoletaPagoRequest;
import org.example.apprrhh.boletaPago.domain.BoletaPago;
import org.mapstruct.*;

@Mapper(componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface BoletaPagoMapper {

    @Mapping(target = "idBoletaPago", ignore = true)
    @Mapping(target = "nomina", ignore = true)  // Se establece manualmente en el servicio
    @Mapping(target = "empleado", ignore = true)  // Se establece manualmente en el servicio
    @Mapping(target = "plantillaBoleta", ignore = true)  // Se establece manualmente en el servicio
    @Mapping(target = "neto", ignore = true)  // Se calcula en el servicio
    @Mapping(target = "boletasDeduccion", ignore = true)  // Se inicializa automáticamente
    BoletaPago toEntity(BoletaPagoRequest request);

    @Mapping(target = "idNomina", source = "nomina.idNomina")
    @Mapping(target = "idEmpleado", source = "empleado.idEmpleado")
    @Mapping(target = "idPlantillaBoleta", source = "plantillaBoleta.idPlantillaBoleta")
    BoletaPagoDTO toDTO(BoletaPago entity);
}