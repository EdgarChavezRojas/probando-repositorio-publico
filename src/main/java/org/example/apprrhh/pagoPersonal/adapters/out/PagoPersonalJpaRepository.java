package org.example.apprrhh.pagoPersonal.adapters.out;

import org.example.apprrhh.pagoPersonal.application.dto.ConsolidadoPagoEmpleadoView;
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
           SELECT p.empleado.idEmpleado as idEmpleado,
                  COUNT(p) as cantidadPagos,
                  SUM(cast(p.monto as bigdecimal)) as totalPagado,
                  AVG(cast(p.monto as bigdecimal)) as promedioPago
           FROM PagoPersonal p
           WHERE p.fechaPago >= :desde AND p.fechaPago <= :hasta
           GROUP BY p.empleado.idEmpleado
           """)
    List<ConsolidadoPagoEmpleadoView> consolidadoPorEmpleadoEntreFechas(@Param("desde") LocalDateTime desde,
                                                                       @Param("hasta") LocalDateTime hasta);

    @Query("""
           SELECT p.empleado.idEmpleado as idEmpleado,
                  COUNT(p) as cantidadPagos,
                  SUM(cast(p.monto as bigdecimal)) as totalPagado,
                  AVG(cast(p.monto as bigdecimal)) as promedioPago
           FROM PagoPersonal p
           WHERE p.fechaPago >= :desde
           GROUP BY p.empleado.idEmpleado
           """)
    List<ConsolidadoPagoEmpleadoView> consolidadoPorEmpleadoDesde(@Param("desde") LocalDateTime desde);

    @Query("""
           SELECT p.empleado.idEmpleado as idEmpleado,
                  COUNT(p) as cantidadPagos,
                  SUM(cast(p.monto as bigdecimal)) as totalPagado,
                  AVG(cast(p.monto as bigdecimal)) as promedioPago
           FROM PagoPersonal p
           WHERE p.fechaPago <= :hasta
           GROUP BY p.empleado.idEmpleado
           """)
    List<ConsolidadoPagoEmpleadoView> consolidadoPorEmpleadoHasta(@Param("hasta") LocalDateTime hasta);

    @Query("""
           SELECT p.empleado.idEmpleado as idEmpleado,
                  COUNT(p) as cantidadPagos,
                  SUM(cast(p.monto as bigdecimal)) as totalPagado,
                  AVG(cast(p.monto as bigdecimal)) as promedioPago
           FROM PagoPersonal p
           GROUP BY p.empleado.idEmpleado
           """)
    List<ConsolidadoPagoEmpleadoView> consolidadoPorEmpleadoTodos();


    @Query("""
           SELECT new org.example.apprrhh.pagoPersonal.application.dto.ConsolidadoPagoNominaDTO(
               p.nomina.idNomina,
               COUNT(p),
               SUM(p.monto)
           )
           FROM PagoPersonal p
           WHERE p.nomina IS NOT NULL
           AND p.fechaPago >= :desde AND p.fechaPago <= :hasta
           GROUP BY p.nomina.idNomina
           """)
    List<ConsolidadoPagoNominaDTO> consolidadoPorNominaEntreFechas(@Param("desde") LocalDateTime desde,
                                                                  @Param("hasta") LocalDateTime hasta);

    @Query("""
           SELECT new org.example.apprrhh.pagoPersonal.application.dto.ConsolidadoPagoNominaDTO(
               p.nomina.idNomina,
               COUNT(p),
               SUM(p.monto)
           )
           FROM PagoPersonal p
           WHERE p.nomina IS NOT NULL
           AND p.fechaPago >= :desde
           GROUP BY p.nomina.idNomina
           """)
    List<ConsolidadoPagoNominaDTO> consolidadoPorNominaDesde(@Param("desde") LocalDateTime desde);

    @Query("""
           SELECT new org.example.apprrhh.pagoPersonal.application.dto.ConsolidadoPagoNominaDTO(
               p.nomina.idNomina,
               COUNT(p),
               SUM(p.monto)
           )
           FROM PagoPersonal p
           WHERE p.nomina IS NOT NULL
           AND p.fechaPago <= :hasta
           GROUP BY p.nomina.idNomina
           """)
    List<ConsolidadoPagoNominaDTO> consolidadoPorNominaHasta(@Param("hasta") LocalDateTime hasta);

    @Query("""
           SELECT new org.example.apprrhh.pagoPersonal.application.dto.ConsolidadoPagoNominaDTO(
               p.nomina.idNomina,
               COUNT(p),
               SUM(p.monto)
           )
           FROM PagoPersonal p
           WHERE p.nomina IS NOT NULL
           GROUP BY p.nomina.idNomina
           """)
    List<ConsolidadoPagoNominaDTO> consolidadoPorNominaTodos();
}
