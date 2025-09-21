package org.example.apprrhh.solicitudVacaciones.domain;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.Optional;

public interface SolicitudVacacionesRepository {
    SolicitudVacaciones save(SolicitudVacaciones entity);
    Optional<SolicitudVacaciones> findById(Long id);
    void deleteById(Long id);
    Page<SolicitudVacaciones> findAll(Pageable pageable);
    Page<SolicitudVacaciones> findByEmpleado(Long idEmpleado, Pageable pageable);
    Page<SolicitudVacaciones> findByEstado(EstadoSolicitudVacaciones estado, Pageable pageable);
    Page<SolicitudVacaciones> findOverlapping(LocalDate desde, LocalDate hasta, Pageable pageable);
}
