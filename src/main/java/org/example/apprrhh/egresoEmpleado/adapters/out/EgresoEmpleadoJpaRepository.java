package org.example.apprrhh.egresoEmpleado.adapters.out;

import org.example.apprrhh.egresoEmpleado.application.dto.ConsolidadoEgresoDTO;
import org.example.apprrhh.egresoEmpleado.domain.EgresoEmpleado;
import org.example.apprrhh.egresoEmpleado.domain.EstadoEgreso;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface EgresoEmpleadoJpaRepository extends JpaRepository<EgresoEmpleado, Long> {
    Page<EgresoEmpleado> findByEmpleado_IdEmpleado(Long idEmpleado, Pageable pageable);

    Page<EgresoEmpleado> findByPeriodo(String periodo, Pageable pageable);

    Page<EgresoEmpleado> findByEstado(EstadoEgreso estado, Pageable pageable);

    @Query("""
        SELECT new org.example.apprrhh.egresoEmpleado.application.dto.ConsolidadoEgresoDTO(
            e.empleado.idEmpleado,
            e.empleado.nroDoc,
            SUM(e.monto),
            e.periodo
        )
        FROM EgresoEmpleado e
        WHERE e.periodo = :periodo
        GROUP BY e.empleado.idEmpleado, e.empleado.nroDoc, e.periodo
    """)
    List<ConsolidadoEgresoDTO> obtenerConsolidadoPorPeriodo(@Param("periodo") String periodo);

    boolean existsByEmpleado_IdEmpleadoAndTipoEgreso_IdTipoEgAndPeriodo(Long idEmpleado, Long idTipoEgreso, String periodo);
}
