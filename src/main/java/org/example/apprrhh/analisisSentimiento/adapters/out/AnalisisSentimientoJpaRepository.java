package org.example.apprrhh.analisisSentimiento.adapters.out;

import org.example.apprrhh.analisisSentimiento.domain.AnalisisSentimiento;
import org.example.apprrhh.analisisSentimiento.domain.OrigenSentimiento;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface AnalisisSentimientoJpaRepository extends JpaRepository<AnalisisSentimiento, Long> {
    Page<AnalisisSentimiento> findByEmpleado_IdEmpleado(Long idEmpleado, Pageable pageable);

    @Query("""
        SELECT a.origen, COUNT(a), AVG(a.score)
        FROM AnalisisSentimiento a
        GROUP BY a.origen
    """)
    List<Object[]> estadisticasPorOrigen();

    @Query("""
        SELECT DATE(a.ts), AVG(a.score)
        FROM AnalisisSentimiento a
        GROUP BY DATE(a.ts)
        ORDER BY DATE(a.ts)
    """)
    List<Object[]> tendenciaDiaria();

    Page<AnalisisSentimiento> findByOrigen(OrigenSentimiento origen, Pageable pageable);

    @Query("""
        SELECT a FROM AnalisisSentimiento a
        WHERE a.ts BETWEEN :desde AND :hasta
        """)
    Page<AnalisisSentimiento> findByRangoFechas(
            @Param("desde") LocalDateTime desde,
            @Param("hasta") LocalDateTime hasta,
            Pageable pageable
    );
}
