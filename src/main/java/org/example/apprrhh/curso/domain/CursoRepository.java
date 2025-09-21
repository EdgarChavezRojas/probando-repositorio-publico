package org.example.apprrhh.curso.domain;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

public interface CursoRepository {
    Page<Curso> findAll(Pageable pageable);
    Optional<Curso> findById(Long id);
    Curso save(Curso curso);
    void deleteById(Long id);
    boolean existsByTituloAndProveedor(String titulo, String proveedor);
    Page<Curso> findByCategoriaIgnoreCase(String categoria, Pageable pageable) ;
    Page<Curso> findByProveedorIgnoreCase(String proveedor, Pageable pageable) ;
    Page<Curso> findByDuracionHorasBetween(Integer minHoras, Integer maxHoras, Pageable pageable) ;
}
