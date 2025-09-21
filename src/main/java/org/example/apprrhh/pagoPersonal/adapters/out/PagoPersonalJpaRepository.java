package org.example.apprrhh.pagoPersonal.adapters.out;

import org.example.apprrhh.pagoPersonal.application.dto.ConsolidadoPagoEmpleadoDTO;
import org.example.apprrhh.pagoPersonal.application.dto.ConsolidadoPagoNominaDTO;
import org.example.apprrhh.pagoPersonal.domain.EstadoPago;
import org.example.apprrhh.pagoPersonal.domain.PagoPersonal;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface PagoPersonalJpaRepository extends JpaRepository<PagoPersonal,Long> {
    Page<PagoPersonal> findByEmpleado_IdEmpleado(Long idEmpleado, Pageable pageable);
    Page<PagoPersonal> findByEstado(EstadoPago estado, Pageable pageable);
    Page<PagoPersonal> findByFechaPagoBetween(LocalDateTime desde, LocalDateTime hasta, Pageable pageable);

    @Query("""
           SELECT new org.example.apprrhh.pagoPersonal.application.dto.ConsolidadoPagoEmpleadoDTO(
               p.empleado.idEmpleado,
               COUNT(p),
               SUM(cast(p.monto as bigdecimal ) ) ,
               AVG(cast(p.monto as bigdecimal ) )
           )
           FROM PagoPersonal p
           WHERE (:desde IS NULL OR p.fechaPago >= :desde)
           AND (:hasta IS NULL OR p.fechaPago <= :hasta)
           GROUP BY p.empleado.idEmpleado
           """)
    List<ConsolidadoPagoEmpleadoDTO> consolidadoPorEmpleado(@Param("desde") LocalDateTime desde,
                                                            @Param("hasta") LocalDateTime hasta);

    // Consolidado por nómina
    @Query("""
           SELECT new org.example.apprrhh.pagoPersonal.application.dto.ConsolidadoPagoNominaDTO(
               p.nomina.idNomina,
               COUNT(p),
               SUM(p.monto)
           )
           FROM PagoPersonal p
           WHERE p.nomina IS NOT NULL
           AND (:desde IS NULL OR p.fechaPago >= :desde)
           AND (:hasta IS NULL OR p.fechaPago <= :hasta)
           GROUP BY p.nomina.idNomina
           """)
    List<ConsolidadoPagoNominaDTO> consolidadoPorNomina(@Param("desde") LocalDateTime desde,
                                                        @Param("hasta") LocalDateTime hasta);
}
