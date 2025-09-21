package org.example.apprrhh.optimTurnos.adapters.out;

import org.example.apprrhh.optimTurnos.domain.OptimTurnos;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface OptimTurnosJpaRepository extends JpaRepository<OptimTurnos, Long> {

    Page<OptimTurnos> findByModelo_IdModelo(Long idModelo, Pageable pageable);

    @Query("""
        SELECT o FROM OptimTurnos o\s
        WHERE o.ts BETWEEN :desde AND :hasta
   \s""")
    Page<OptimTurnos> findByPeriodoFechas(@Param("desde") LocalDateTime desde,
                                          @Param("hasta") LocalDateTime hasta,
                                          Pageable pageable);

    @Query("""
        SELECT o.periodo, COUNT(o), MAX(o.ts)\s
        FROM OptimTurnos o
        GROUP BY o.periodo
   \s""")
    List<Object[]> obtenerResumenPorPeriodo();
    Page<OptimTurnos> findByPeriodo(String periodo, Pageable pageable);


    @Query("SELECT o FROM OptimTurnos o ORDER BY o.ts DESC")
    Page<OptimTurnos> findRecientes(Pageable pageable);

    boolean existsByPeriodoAndModelo_IdModelo(String periodo, Long idModelo);
}