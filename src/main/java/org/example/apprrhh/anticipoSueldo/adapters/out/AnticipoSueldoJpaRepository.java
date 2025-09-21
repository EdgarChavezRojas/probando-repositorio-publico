package org.example.apprrhh.anticipoSueldo.adapters.out;

import org.example.apprrhh.anticipoSueldo.application.dto.AnticipoSueldoReporteDTO;
import org.example.apprrhh.anticipoSueldo.application.dto.AnticipoSueldoReporteMensualDTO;
import org.example.apprrhh.anticipoSueldo.domain.AnticipoSueldo;
import org.example.apprrhh.anticipoSueldo.domain.EstadoAnticipo;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface AnticipoSueldoJpaRepository extends JpaRepository<AnticipoSueldo, Long> {
    Page<AnticipoSueldo> findByEmpleado_IdEmpleado(Long idEmpleado, Pageable pageable);

    Page<AnticipoSueldo> findByEstadoAprobacion(EstadoAnticipo estado, Pageable pageable);

    @Query("SELECT a FROM AnticipoSueldo a WHERE a.fechaSolicitud BETWEEN :desde AND :hasta")
    Page<AnticipoSueldo> findByRangoFechas(@Param("desde") LocalDate desde,
                                           @Param("hasta") LocalDate hasta,
                                           Pageable pageable);
    @Query("""
        SELECT new org.example.apprrhh.anticipoSueldo.application.dto.AnticipoSueldoReporteDTO(
            a.estadoAprobacion,
            COUNT(a),
            SUM(a.monto),
            AVG(a.monto)
        )
        FROM AnticipoSueldo a
        GROUP BY a.estadoAprobacion
    """)
    List<AnticipoSueldoReporteDTO> obtenerConsolidadoPorEstado();

    @Query("""
        SELECT new org.example.apprrhh.anticipoSueldo.application.dto.AnticipoSueldoReporteMensualDTO(
            FUNCTION('TO_CHAR', a.fechaSolicitud, 'YYYY-MM'),
            COUNT(a),
            SUM(a.monto),
            AVG(a.monto)
        )
        FROM AnticipoSueldo a
        GROUP BY FUNCTION('TO_CHAR', a.fechaSolicitud, 'YYYY-MM')
        ORDER BY FUNCTION('TO_CHAR', a.fechaSolicitud, 'YYYY-MM')
    """)
    List<AnticipoSueldoReporteMensualDTO> obtenerConsolidadoMensual();


    boolean existsByEmpleado_IdEmpleadoAndEstadoAprobacionIn(Long idEmpleado, List<EstadoAnticipo> estados);

    Long countByEmpleado_IdEmpleadoAndFechaSolicitudBetween(Long idEmpleado, LocalDate inicio, LocalDate fin);

    @Query("""
    SELECT SUM(a.monto)
    FROM AnticipoSueldo a
    WHERE a.empleado.idEmpleado = :idEmpleado
    AND a.fechaSolicitud BETWEEN :inicio AND :fin
""")
    Optional<BigDecimal> sumMontoByEmpleadoAndPeriodo(
            @Param("idEmpleado") Long idEmpleado,
            @Param("inicio") LocalDate inicio,
            @Param("fin") LocalDate fin
    );
}
