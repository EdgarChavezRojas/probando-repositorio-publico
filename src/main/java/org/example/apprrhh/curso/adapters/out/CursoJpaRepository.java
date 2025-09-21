package org.example.apprrhh.curso.adapters.out;

import org.example.apprrhh.curso.domain.Curso;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CursoJpaRepository extends JpaRepository<Curso,Long> {
    boolean existsByTituloAndProveedor(String titulo, String proveedor);
    Page<Curso> findByCategoriaIgnoreCase(String categoria, Pageable pageable) ;
    Page<Curso> findByProveedorIgnoreCase(String proveedor, Pageable pageable) ;
    Page<Curso> findByDuracionHorasBetween(Integer minHoras, Integer maxHoras, Pageable pageable) ;
}
