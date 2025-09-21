package org.example.apprrhh.marcacion.domain;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
public interface MarcacionRepository {
    Marcacion save(Marcacion marcacion);
    Optional<Marcacion> findById(Long id);
    Page<Marcacion> findAll(Pageable pageable);
    void deleteById(Long id);
    boolean existsById(Long id);
    List<Marcacion> findByEmpleadoIdAndFecha(Long idEmpleado, LocalDate fecha);
    Page<Marcacion> findByEmpleadoIdAndFechaBetween(Long idEmpleado, LocalDate desde, LocalDate hasta, Pageable pageable);
}
