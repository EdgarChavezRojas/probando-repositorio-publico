package org.example.apprrhh.liquidacionAsistenciaDetalle.application.mapper;
import org.example.apprrhh.liquidacionAsistenciaDetalle.application.dto.LiquidacionAsistenciaDetalleDTO;
import org.example.apprrhh.liquidacionAsistenciaDetalle.application.dto.LiquidacionAsistenciaDetalleRequest;
import org.example.apprrhh.liquidacionAsistenciaDetalle.domain.LiquidacionAsistenciaDetalle;
import org.mapstruct.*;

@Mapper(componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface LiquidacionAsistenciaDetalleMapper {


    @Mappings({
            @Mapping(target = "idLiquidacionAsistenciaDetalle", source = "idLiquidacionAsistenciaDetalle"),
            @Mapping(target = "idLiquidacionAsistencia", source = "liquidacionAsistencia.idLiquidacionAsistencia"),
            @Mapping(target = "idEmpleado", source = "empleado.idEmpleado")
    })
    LiquidacionAsistenciaDetalleDTO toDTO(LiquidacionAsistenciaDetalle entity);


    @Mappings({
            @Mapping(target = "idLiquidacionAsistenciaDetalle", ignore = true),
            @Mapping(target = "liquidacionAsistencia.idLiquidacionAsistencia", source = "idLiquidacionAsistencia"),
            @Mapping(target = "empleado.idEmpleado", source = "idEmpleado")
    })
    LiquidacionAsistenciaDetalle toEntity(LiquidacionAsistenciaDetalleRequest request);


    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mappings({
            @Mapping(target = "liquidacionAsistencia.idLiquidacionAsistencia", source = "idLiquidacionAsistencia"),
            @Mapping(target = "empleado.idEmpleado", source = "idEmpleado")
    })
    void updateFromRequest(LiquidacionAsistenciaDetalleRequest request,
                           @MappingTarget LiquidacionAsistenciaDetalle entity);
}