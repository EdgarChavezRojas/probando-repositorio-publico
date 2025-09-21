package org.example.apprrhh.salidaEmpleado.application.mapper;

import org.example.apprrhh.auth.domain.Usuario;
import org.example.apprrhh.salidaEmpleado.application.dto.SalidaEmpleadoDTO;
import org.example.apprrhh.salidaEmpleado.application.dto.SalidaEmpleadoRequest;
import org.example.apprrhh.salidaEmpleado.domain.SalidaEmpleado;
import org.mapstruct.*;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface SalidaEmpleadoMapper {

    @Mapping(target = "idEmpleado", source = "empleado.idEmpleado")
    @Mapping(target = "nroDoc", source = "empleado.nroDoc")
    @Mapping(target = "idTipoSalida", source = "tipoSalida.idTipoSalida")
    @Mapping(target = "descTipoSalida", source = "tipoSalida.descripcion")
    @Mapping(target = "autorizadoPorId", source = "autorizadoPor.idUsuario")
    // fijate que el nombre del campo DTO coincide exactamente ("autorizadoPorNombr" -> "autorizadoPorNombre")
    @Mapping(target = "autorizadoPorNombr", source = "autorizadoPor.username")
    SalidaEmpleadoDTO toDTO(SalidaEmpleado entity);

    // => convertir Long (id) a Usuario usando método nombrado
    @Mapping(target = "idSalida", ignore = true)
    @Mapping(target = "empleado.idEmpleado", source = "idEmpleado")
    @Mapping(target = "tipoSalida.idTipoSalida", source = "idTipoSalida")
    @Mapping(target = "autorizadoPor", source = "autorizadoPor", qualifiedByName = "mapUsuarioFromId")
    SalidaEmpleado toEntity(SalidaEmpleadoRequest request);

    // update: aplica la misma conversión para el campo autorizadoPor
    @Mapping(target = "autorizadoPor", source = "autorizadoPor", qualifiedByName = "mapUsuarioFromId")
    void updateFromRequest(SalidaEmpleadoRequest request, @MappingTarget SalidaEmpleado entity);

    // ==== helper que MapStruct reconocerá ====
    @Named("mapUsuarioFromId")
    default Usuario mapUsuarioFromId(Long idUsuario) {
        if (idUsuario == null) return null;
        Usuario u = new Usuario();
        u.setIdUsuario(idUsuario); // asegúrate que Usuario tenga setIdUsuario(Long)
        return u;
    }
}