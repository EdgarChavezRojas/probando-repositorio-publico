package org.example.apprrhh.jornadaDiaria.domain;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface JornadaDiariaRepository {
    JornadaDiaria save(JornadaDiaria entity);
    Optional<JornadaDiaria> findById(Long id);
    Page<JornadaDiaria> findAll(Pageable pageable);
    void deleteById(Long id);

    Optional<JornadaDiaria> findByEmpleadoIdAndFecha(Long idEmpleado, LocalDate fecha);
    Page<JornadaDiaria> findByEmpleadoIdAndFechaBetween(Long idEmpleado, LocalDate desde, LocalDate hasta, Pageable pageable);
}
