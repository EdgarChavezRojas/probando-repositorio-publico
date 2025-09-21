package org.example.apprrhh.justificacion.domain;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

public interface JustificacionRepository {
    Justificacion save(Justificacion justificacion);
    Optional<Justificacion> findById(Long id);
    Page<Justificacion> findByEmpleado(Long idEmpleado, Pageable pageable);
    Page<Justificacion> findByEstado(EstadoJustificacion estado, Pageable pageable);
    void deleteById(Long id);
    Page<Justificacion> findByEmpleadoAndEstado(Long idEmpleado, EstadoJustificacion estado, Pageable pageable);
    Page<Justificacion> findAll(Pageable pageable);
}