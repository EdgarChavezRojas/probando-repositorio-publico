package org.example.apprrhh.TipoPago.application.mapper;

import org.example.apprrhh.TipoPago.application.dto.TipoPagoDTO;
import org.example.apprrhh.TipoPago.application.dto.TipoPagoRequest;
import org.example.apprrhh.TipoPago.domain.TipoPago;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface TipoPagoMapper {

    TipoPagoDTO toDto(TipoPago tipoPago);

    @Mapping(target = "idTipoPago", ignore = true)
    TipoPago toEntity(TipoPagoRequest request);

    void updateEntityFromRequest(TipoPagoRequest request, @MappingTarget TipoPago tipoPago);
}