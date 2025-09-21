package org.example.apprrhh.solicitud.domain;

import org.example.apprrhh.solicitud.application.dto.EstadisticaEstadoDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface SolicitudRepository {
    Solicitud save(Solicitud entity);
    Optional<Solicitud> findById(Long id);
    void deleteById(Long id);
    Page<Solicitud> findAll(Pageable pageable);

    Page<Solicitud> findByEmpleado(Long idEmpleado, Pageable pageable);
    Page<Solicitud> findByEstado(EstadoSolicitud estado, Pageable pageable);
    Page<Solicitud> findByTipo(TipoSolicitud tipo, Pageable pageable);
    Page<Solicitud> findByFechaSolicitudBetween(LocalDate desde, LocalDate hasta, Pageable pageable);
    Page<Solicitud> findByEmpleadoAndEstado(Long idEmpleado, EstadoSolicitud estado, Pageable pageable);
    List<Object[]> obtenerResumenPorTipo();
    List<EstadisticaEstadoDTO> countByEstado();
}
