package org.example.apprrhh.vacante.domain;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

public interface VacanteRepository {
    Vacante save(Vacante vacante);
    Optional<Vacante> findById(Long id);
    Page<Vacante> findAll(Pageable pageable);
    void deleteById(Long id);

    Page<Vacante> findByEstado(EstadoVacante estado, Pageable pageable);
    Page<Vacante> findByTituloContainingIgnoreCase(String titulo, Pageable pageable);
}
