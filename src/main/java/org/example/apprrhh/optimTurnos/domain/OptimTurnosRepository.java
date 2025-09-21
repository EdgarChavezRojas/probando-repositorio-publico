package org.example.apprrhh.optimTurnos.domain;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface OptimTurnosRepository {

    OptimTurnos save(OptimTurnos entity);

    Optional<OptimTurnos> findById(Long id);

    void deleteById(Long id);

    Page<OptimTurnos> findAll(Pageable pageable);

    Page<OptimTurnos> findByPeriodo(String periodo, Pageable pageable);

    Page<OptimTurnos> findByModelo(Long idModelo, Pageable pageable);

    Page<OptimTurnos> findRecientes(Pageable pageable);

    boolean existsByPeriodoAndModelo(String periodo, Long idModelo);
    List<Object[]> obtenerResumenPorPeriodo();
    Page<OptimTurnos> findByPeriodoFechas( LocalDateTime desde,
                                           LocalDateTime hasta,
                                          Pageable pageable);
}