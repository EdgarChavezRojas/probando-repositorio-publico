package org.example.apprrhh.auth.adapters.out.db;

import lombok.RequiredArgsConstructor;
import org.example.apprrhh.auth.domain.Usuario;
import org.example.apprrhh.auth.domain.UsuarioRepository;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class UsuarioRepositoryAdapter implements UsuarioRepository {
    private final UsuarioJpaRepository jpa;

    @Override
    public Optional<Usuario> findByEmail(String email){ return jpa.findByEmail(email); }



    @Override
    public Usuario save(Usuario u){ return jpa.save(u); }

    public Optional<Usuario> findById(Long id){ return jpa.findById(id); }
}
