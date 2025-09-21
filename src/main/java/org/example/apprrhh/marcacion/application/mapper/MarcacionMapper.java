package org.example.apprrhh.marcacion.application.mapper;
import org.example.apprrhh.marcacion.application.dto.MarcacionDTO;
import org.example.apprrhh.marcacion.application.dto.MarcacionRequest;
import org.example.apprrhh.marcacion.domain.Marcacion;
import org.example.apprrhh.marcacion.domain.OrigenMarcacion;
import org.example.apprrhh.marcacion.domain.TipoMarcacion;
import org.mapstruct.*;

@Mapper(componentModel = "spring",
unmappedTargetPolicy = ReportingPolicy.IGNORE,
imports = {TipoMarcacion.class, OrigenMarcacion.class})
public interface MarcacionMapper {

    @Mapping(target = "idEmpleado", source = "empleado.idEmpleado")
    @Mapping(target = "tipo", source = "tipo")
    @Mapping(target = "origen", source = "origen")
    MarcacionDTO toDTO(Marcacion entity);

    @Mapping(target = "idMarc", ignore = true)
    @Mapping(target = "empleado.idEmpleado", source = "idEmpleado")
    @Mapping(target = "tipo", expression = "java(TipoMarcacion.valueOf(request.tipo().toUpperCase()))")
    @Mapping(target = "origen", expression = "java(OrigenMarcacion.valueOf(request.origen().toUpperCase()))")
    Marcacion toEntity(MarcacionRequest request);

    @Mapping(target = "idMarc", ignore = true)
    @Mapping(target = "empleado.idEmpleado", source = "idEmpleado")
    @Mapping(target = "tipo", expression = "java(TipoMarcacion.valueOf(dto.tipo().toUpperCase()))")
    @Mapping(target = "origen", expression = "java(dto.origen() != null ? OrigenMarcacion.valueOf(dto.origen().toUpperCase()) : null)")
    Marcacion toEntityFromDTO(MarcacionDTO dto);
}