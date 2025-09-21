package org.example.apprrhh.pasoFlujo.domain;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;

public interface PasoFlujoRepository {
    PasoFlujo save(PasoFlujo entity);
    Optional<PasoFlujo> findById(Long id);
    void deleteById(Long id);
    Page<PasoFlujo> findAll(Pageable pageable);
    Page<PasoFlujo> findByFlujo(Long idFlujo, Pageable pageable);
    boolean existsByFlujoAndOrden(Long idFlujo, Integer orden);
}
