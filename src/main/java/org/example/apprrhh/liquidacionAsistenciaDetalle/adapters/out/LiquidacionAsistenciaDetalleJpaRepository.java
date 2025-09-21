package org.example.apprrhh.liquidacionAsistenciaDetalle.adapters.out;

import org.example.apprrhh.liquidacionAsistenciaDetalle.application.dto.ConsolidadoEmpleadoDTO;
import org.example.apprrhh.liquidacionAsistenciaDetalle.domain.LiquidacionAsistenciaDetalle;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface LiquidacionAsistenciaDetalleJpaRepository extends JpaRepository<LiquidacionAsistenciaDetalle,Long> {
    Page<LiquidacionAsistenciaDetalle> findByLiquidacionAsistencia_IdLiquidacionAsistencia(Long liquidacionAsistenciaIdLiquidacionAsistencia, Pageable pageable);
    List<LiquidacionAsistenciaDetalle> findByEmpleado_IdEmpleado(Long idEmpleado);
    Optional<LiquidacionAsistenciaDetalle> findByLiquidacionAsistencia_IdLiquidacionAsistenciaAndEmpleado_IdEmpleado(Long idLiq, Long idEmpleado);

    Page<LiquidacionAsistenciaDetalle> findByEmpleado_IdEmpleado(Long empleadoIdEmpleado, Pageable pageable);
    @Query("""
           SELECT new org.example.apprrhh.liquidacionAsistenciaDetalle.application.dto.ConsolidadoEmpleadoDTO(
               d.empleado.idEmpleado,
               SUM(COALESCE(d.tardanzaMin, 0)),
               SUM(COALESCE(d.extraMin, 0)),
               SUM(COALESCE(CAST(d.descuentoMonto as bigdecimal), CAST(0 as bigdecimal))),
               SUM(COALESCE(CAST(d.extraMonto     as bigdecimal), CAST(0 as bigdecimal)))
           )
           FROM LiquidacionAsistenciaDetalle d
           WHERE d.empleado.idEmpleado = :idEmpleado
           GROUP BY d.empleado.idEmpleado
           """)
    ConsolidadoEmpleadoDTO obtenerConsolidadoPorEmpleado(@Param("idEmpleado") Long idEmpleado);

    @Query("""
       SELECT new org.example.apprrhh.liquidacionAsistenciaDetalle.application.dto.ConsolidadoEmpleadoDTO(
           d.empleado.idEmpleado,
           SUM(COALESCE(d.tardanzaMin, 0)),
           SUM(COALESCE(d.extraMin, 0)),
           SUM(COALESCE(CAST(d.descuentoMonto as bigdecimal), CAST(0 as bigdecimal))),
           SUM(COALESCE(CAST(d.extraMonto     as bigdecimal), CAST(0 as bigdecimal)))
       )
       FROM LiquidacionAsistenciaDetalle d
       WHERE d.liquidacionAsistencia.idLiquidacionAsistencia = :idLiquidacionAsistencia
       GROUP BY d.empleado.idEmpleado
       """)
    Page<ConsolidadoEmpleadoDTO> obtenerConsolidadoPorLiquidacion(
            @Param("idLiquidacionAsistencia") Long idLiquidacionAsistencia, Pageable pageable
    );
}
