package org.example.apprrhh.liquidacionAsistencia.adapters.out;

import org.example.apprrhh.liquidacionAsistencia.domain.EstadoLiquidacion;
import org.example.apprrhh.liquidacionAsistencia.domain.LiquidacionAsistencia;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface LiquidacionAsistenciaJpaRepository extends JpaRepository<LiquidacionAsistencia, Long> {
    Page<LiquidacionAsistencia> findByEstado(EstadoLiquidacion estado, Pageable pageable);

    Page<LiquidacionAsistencia> findByPeriodo(String periodo, Pageable pageable);

    Optional<LiquidacionAsistencia> findByNominaIdNominaAndPeriodo(Long idNomina, String periodo);
    Page<LiquidacionAsistencia> findByFechaProceso(LocalDate fecha, Pageable pageable);

    boolean existsByNomina_IdNominaAndPeriodo(Long idNomina, String periodo);
}
