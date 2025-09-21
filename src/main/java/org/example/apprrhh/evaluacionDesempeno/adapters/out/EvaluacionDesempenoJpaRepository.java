package org.example.apprrhh.evaluacionDesempeno.adapters.out;

import org.example.apprrhh.evaluacionDesempeno.application.dto.ConsolidadoEvaluacionDTO;
import org.example.apprrhh.evaluacionDesempeno.domain.EvaluacionDesempeno;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface EvaluacionDesempenoJpaRepository extends JpaRepository<EvaluacionDesempeno, Long> {
    Page<EvaluacionDesempeno> findByEmpleado_IdEmpleado(Long idEmpleado, Pageable pageable);

    @Query("""
    SELECT new org.example.apprrhh.evaluacionDesempeno.application.dto.ConsolidadoEvaluacionDTO(
        e.empleado.idEmpleado,
        e.empleado.nroDoc,
        AVG(e.puntajeTotal),
        COUNT(e),
        (SELECT ed.comentarios\s
         FROM EvaluacionDesempeno ed
         WHERE ed.empleado.idEmpleado = e.empleado.idEmpleado
         ORDER BY ed.idEvaluacion DESC
         LIMIT 1)
    )
    FROM EvaluacionDesempeno e
    GROUP BY e.empleado.idEmpleado, e.empleado.nroDoc
""")
    List<ConsolidadoEvaluacionDTO> obtenerConsolidado();

    @Query("""
        SELECT e FROM EvaluacionDesempeno e
        WHERE e.periodo = :periodo
    """)
    Page<EvaluacionDesempeno> findByPeriodo(@Param("periodo") String periodo, Pageable pageable);
}
