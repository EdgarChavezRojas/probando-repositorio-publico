package org.example.apprrhh.documento.application.mapper;

import org.example.apprrhh.documento.application.dto.DocumentoDTO;
import org.example.apprrhh.documento.application.dto.DocumentoRequest;
import org.example.apprrhh.documento.domain.Documento;
import org.example.apprrhh.documento.domain.TipoDocumento;
import org.mapstruct.*;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE,
imports = {TipoDocumento.class})
public interface DocumentoMapper {

    @Mapping(target = "idEmpleado", source = "empleado.idEmpleado")
    DocumentoDTO toDTO(Documento entity);

    @Mapping(target = "idDocumento", ignore = true)
    @Mapping(target = "empleado.idEmpleado", source = "idEmpleado")
    @Mapping(target = "fechaSubida", ignore = true)
    Documento toEntity(DocumentoRequest request);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "empleado.idEmpleado", source = "idEmpleado")
    @Mapping(target = "fechaSubida", ignore = true)
    void updateFromRequest(DocumentoRequest request, @MappingTarget Documento entity);
}