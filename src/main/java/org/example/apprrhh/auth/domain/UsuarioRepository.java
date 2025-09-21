package org.example.apprrhh.auth.domain;

import java.util.Optional;

public interface UsuarioRepository {
    Optional<Usuario> findByEmail(String email);
    Usuario save(Usuario u);
    Optional<Usuario> findById(Long usuarioId);
}
