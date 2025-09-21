package org.example.apprrhh.curso.adapters.out;

import lombok.RequiredArgsConstructor;
import org.example.apprrhh.curso.domain.Curso;
import org.example.apprrhh.curso.domain.CursoRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class CursoRepositoryAdapter implements CursoRepository {
    private final CursoJpaRepository cursoJpaRepository;

    @Override
    public Page<Curso> findAll(Pageable pageable) {
        return cursoJpaRepository.findAll(pageable);
    }

    @Override
    public Optional<Curso> findById(Long id) {
        return cursoJpaRepository.findById(id);
    }

    @Override
    public Curso save(Curso curso) {
        return cursoJpaRepository.save(curso);
    }

    @Override
    public void deleteById(Long id) {
        cursoJpaRepository.deleteById(id);
    }

    @Override
    public boolean existsByTituloAndProveedor(String titulo, String proveedor) {
        return cursoJpaRepository.existsByTituloAndProveedor(titulo, proveedor);
    }

    @Override
    public Page<Curso> findByCategoriaIgnoreCase(String categoria, Pageable pageable) {
        return cursoJpaRepository.findByCategoriaIgnoreCase(categoria, pageable);
    }

    @Override
    public Page<Curso> findByProveedorIgnoreCase(String proveedor, Pageable pageable) {
        return cursoJpaRepository.findByProveedorIgnoreCase(proveedor, pageable);
    }

    @Override
    public Page<Curso> findByDuracionHorasBetween(Integer minHoras, Integer maxHoras, Pageable pageable) {
        return cursoJpaRepository.findByDuracionHorasBetween(minHoras, maxHoras, pageable);
    }
}