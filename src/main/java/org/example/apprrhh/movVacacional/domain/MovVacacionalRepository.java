package org.example.apprrhh.movVacacional.domain;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface MovVacacionalRepository {
    MovVacacional save(MovVacacional entity);

    Optional<MovVacacional> findById(Long id);

    void deleteById(Long id);

    Page<MovVacacional> findAll(Pageable pageable);

    Page<MovVacacional> findByEmpleado(Long idEmpleado, Pageable pageable);

    Page<MovVacacional> findByFechaBetween(LocalDate desde, LocalDate hasta, Pageable pageable);

    Page<MovVacacional> findByTipo(String tipo, Pageable pageable);

    Page<MovVacacional> findByOrigen(String origen, Pageable pageable);
}