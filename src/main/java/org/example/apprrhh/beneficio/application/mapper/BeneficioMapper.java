package org.example.apprrhh.beneficio.application.mapper;

import org.example.apprrhh.beneficio.application.dto.BeneficioDTO;
import org.example.apprrhh.beneficio.application.dto.BeneficioRequest;
import org.example.apprrhh.beneficio.domain.Beneficio;
import org.mapstruct.*;

@Mapper(componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface BeneficioMapper {
    @Mapping(source = "idBeneficio", target = "idBeneficio")
     BeneficioDTO toDto(Beneficio beneficio);

    @Mapping(target = "idBeneficio", ignore = true)
    Beneficio toEntity(BeneficioRequest request);

    void updateEntityFromRequest(BeneficioRequest request, @MappingTarget Beneficio beneficio);
}
