package org.example.apprrhh.auth.application.mapper;

import org.example.apprrhh.auth.application.dto.UserDTO;
import org.example.apprrhh.auth.domain.Usuario;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface UsuarioMapper {
    UserDTO toDto(Usuario u);
}