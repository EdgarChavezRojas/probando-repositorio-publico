package org.example.apprrhh.solicitudVacaciones.adapters.out;

import lombok.RequiredArgsConstructor;
import org.example.apprrhh.solicitudVacaciones.domain.EstadoSolicitudVacaciones;
import org.example.apprrhh.solicitudVacaciones.domain.SolicitudVacaciones;
import org.example.apprrhh.solicitudVacaciones.domain.SolicitudVacacionesRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class SolicitudVacacionesRepositoryAdapter implements SolicitudVacacionesRepository {
    private final SolicitudVacacionesJpaRepository jpa;

    @Override public SolicitudVacaciones save(SolicitudVacaciones entity) { return jpa.save(entity); }
    @Override public Optional<SolicitudVacaciones> findById(Long id) { return jpa.findById(id); }
    @Override public void deleteById(Long id) { jpa.deleteById(id); }
    @Override public Page<SolicitudVacaciones> findAll(Pageable pageable) { return jpa.findAll(pageable); }
    @Override public Page<SolicitudVacaciones> findByEmpleado(Long idEmpleado, Pageable pageable) { return jpa.findByEmpleado_IdEmpleado(idEmpleado, pageable); }

    @Override
    public Page<SolicitudVacaciones> findByEstado(EstadoSolicitudVacaciones estado, Pageable pageable) {
        return jpa.findByEstado(estado, pageable);
    }

    @Override
    public Page<SolicitudVacaciones> findOverlapping(LocalDate desde, LocalDate hasta, Pageable pageable) {
        return jpa.findOverlapping(desde, hasta, pageable);
    }

}
