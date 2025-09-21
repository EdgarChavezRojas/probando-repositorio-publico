package org.example.apprrhh.capacitacion.domain;

import org.example.apprrhh.capacitacion.application.dto.ConsolidadoCapacitacionDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface CapacitacionRepository {

    Capacitacion save(Capacitacion entity);

    Optional<Capacitacion> findById(Long id);

    void deleteById(Long id);

    Page<Capacitacion> findAll(Pageable pageable);

    Page<Capacitacion> findByEmpleado(Long idEmpleado, Pageable pageable);

    Page<Capacitacion> findByCurso(Long idCurso, Pageable pageable);

    Page<Capacitacion> findByFechaBetween(LocalDate desde, LocalDate hasta, Pageable pageable);

    boolean existsByEmpleadoAndCurso(Long idEmpleado, Long idCurso);
    List<ConsolidadoCapacitacionDTO> obtenerConsolidadoPorEmpleado();
    Page<Capacitacion> findByFiltros(
          Long idCurso,
           LocalDate desde,
            LocalDate hasta,
            Boolean certificado,
            Pageable pageable
    );
}