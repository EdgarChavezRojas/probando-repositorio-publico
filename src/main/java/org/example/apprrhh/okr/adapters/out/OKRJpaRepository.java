package org.example.apprrhh.okr.adapters.out;

import org.example.apprrhh.okr.application.dto.OKRCumplimientoDTO;
import org.example.apprrhh.okr.application.dto.OKRDashboardResumenDTO;
import org.example.apprrhh.okr.application.dto.OKRRankingDTO;
import org.example.apprrhh.okr.domain.OKR;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface OKRJpaRepository extends JpaRepository<OKR, Long> {
    Page<OKR> findByEvaluacion_IdEvaluacion(Long idEvaluacion, Pageable pageable);

    boolean existsByEvaluacion_IdEvaluacionAndKpiIgnoreCase(Long idEvaluacion, String kpi);


    @Query("""
        SELECT new org.example.apprrhh.okr.application.dto.OKRCumplimientoDTO(
           e.idEvaluacion,
           AVG(CASE WHEN o.meta > 0 THEN (o.resultado / o.meta) ELSE 0 END),
           COUNT(o)
        )
        FROM OKR o
        JOIN o.evaluacion e
        WHERE e.idEvaluacion = :idEval
        GROUP BY e.idEvaluacion
    """)
    OKRCumplimientoDTO cumplimientoPromedioPorEvaluacion(@Param("idEval") Long idEvaluacion);


    @Query("""
        SELECT new org.example.apprrhh.okr.application.dto.OKRRankingDTO(
           emp.idEmpleado,
           emp.nroDoc,
           AVG(CASE WHEN o.meta > 0 THEN (o.resultado / o.meta) ELSE 0 END),
           COUNT(o)
        )
        FROM OKR o
        JOIN o.evaluacion e
        JOIN e.empleado emp
        WHERE e.periodo = :periodo
        GROUP BY emp.idEmpleado, emp.nroDoc
        ORDER BY AVG(CASE WHEN o.meta > 0 THEN (o.resultado / o.meta) ELSE 0 END) DESC
    """)
    Page<OKRRankingDTO> rankingPorPeriodo(@Param("periodo") String periodo, Pageable pageable);


    @Query("""
        SELECT new org.example.apprrhh.okr.application.dto.OKRDashboardResumenDTO(
           e.periodo,
           COUNT(o),
           AVG(CASE WHEN o.meta > 0 THEN (o.resultado / o.meta) ELSE 0 END),
           COUNT(DISTINCT e.idEvaluacion)
        )
        FROM OKR o
        JOIN o.evaluacion e
        WHERE e.periodo BETWEEN :desde AND :hasta
        GROUP BY e.periodo
        ORDER BY e.periodo ASC
    """)
    Page<OKRDashboardResumenDTO> resumenDashboardEntrePeriodos(@Param("desde") String desde,
                                                               @Param("hasta") String hasta,
                                                               Pageable pageable);
}
