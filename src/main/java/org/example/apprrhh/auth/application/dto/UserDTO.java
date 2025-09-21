package org.example.apprrhh.auth.application.dto;

import org.example.apprrhh.auth.domain.Role;



public record UserDTO(Long idUsuario, String username, String email, Boolean activo, Role role) {
}
