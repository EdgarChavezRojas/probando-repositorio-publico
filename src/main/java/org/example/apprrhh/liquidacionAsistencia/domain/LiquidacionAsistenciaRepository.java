package org.example.apprrhh.liquidacionAsistencia.domain;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface LiquidacionAsistenciaRepository {
    LiquidacionAsistencia save(LiquidacionAsistencia entity);

    Optional<LiquidacionAsistencia> findById(Long id);

    Page<LiquidacionAsistencia> findByEstado(EstadoLiquidacion estado, Pageable pageable);

    Page<LiquidacionAsistencia> findByPeriodo(String periodo, Pageable pageable);

    Optional<LiquidacionAsistencia> findByNominaAndPeriodo(Long idNomina, String periodo);

    void deleteById(Long id);
    Page<LiquidacionAsistencia> findByFechaProceso(LocalDate fecha, Pageable pageable);

    boolean existsByNomina_IdNominaAndPeriodo(Long idNomina, String periodo);
    Page<LiquidacionAsistencia> findAll(Pageable pageable);
    boolean existsById(Long id);
}
