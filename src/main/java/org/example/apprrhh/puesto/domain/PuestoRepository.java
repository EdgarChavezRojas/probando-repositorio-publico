package org.example.apprrhh.puesto.domain;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

public interface PuestoRepository {
    Page<Puesto> findAll(Pageable pageable);
    Optional<Puesto> findById(Long id);
    Puesto save(Puesto puesto);
    void deleteById(Long id);
    boolean existsByTituloAndNivel(String titulo, String nivel);
    Puesto findByTituloAndNivel(String titulo, String nivel);
    Page<Puesto> findByEstado(Boolean estado, Pageable pageable);
}