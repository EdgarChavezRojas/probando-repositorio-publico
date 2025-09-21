package org.example.apprrhh.solicitud.adapters.out;

import lombok.RequiredArgsConstructor;
import org.example.apprrhh.solicitud.application.dto.EstadisticaEstadoDTO;
import org.example.apprrhh.solicitud.domain.EstadoSolicitud;
import org.example.apprrhh.solicitud.domain.Solicitud;
import org.example.apprrhh.solicitud.domain.SolicitudRepository;
import org.example.apprrhh.solicitud.domain.TipoSolicitud;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class SolicitudRepositoryAdapter implements SolicitudRepository {

    private final SolicitudJpaRepository jpa;

    @Override
    public Solicitud save(Solicitud entity) {
        return jpa.save(entity);
    }

    @Override
    public Optional<Solicitud> findById(Long id) {
        return jpa.findById(id);
    }

    @Override
    public void deleteById(Long id) {
        jpa.deleteById(id);
    }

    @Override
    public Page<Solicitud> findAll(Pageable pageable) {
        return jpa.findAll(pageable);
    }

    @Override
    public Page<Solicitud> findByEmpleado(Long idEmpleado, Pageable pageable) {
        return jpa.findByEmpleado_IdEmpleado(idEmpleado, pageable);
    }

    @Override
    public Page<Solicitud> findByEstado(EstadoSolicitud estado, Pageable pageable) {
        return jpa.findByEstado(estado, pageable);
    }

    @Override
    public Page<Solicitud> findByTipo(TipoSolicitud tipo, Pageable pageable) {
        return jpa.findByTipo(tipo, pageable);
    }

    @Override
    public Page<Solicitud> findByFechaSolicitudBetween(LocalDate desde, LocalDate hasta, Pageable pageable) {
        return jpa.findByFechaSolicitudBetween(desde, hasta, pageable);
    }

    @Override
    public Page<Solicitud> findByEmpleadoAndEstado(Long idEmpleado, EstadoSolicitud estado, Pageable pageable) {
        return jpa.findByEmpleado_IdEmpleadoAndEstado(idEmpleado, estado, pageable);
    }

    @Override
    public List<Object[]> obtenerResumenPorTipo() {
        return jpa.obtenerResumenPorTipo();
    }


    @Override
    public List<EstadisticaEstadoDTO> countByEstado() {
        return jpa.countByEstado();
    }
}