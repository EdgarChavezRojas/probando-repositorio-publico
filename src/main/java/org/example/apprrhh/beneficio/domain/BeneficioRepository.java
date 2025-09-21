package org.example.apprrhh.beneficio.domain;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

public interface BeneficioRepository {
    Page<Beneficio> findAll(Pageable pageable);
    Optional<Beneficio> findById(Long id);
    Beneficio save(Beneficio beneficio);
    void deleteById(Long id);
    boolean existsByNombreIgnoreCase(String nombre);
    Page<Beneficio> searchByNombre(String nombre, Pageable pageable);
    Page<Beneficio> searchByTipo(String tipo, Pageable pageable);
}