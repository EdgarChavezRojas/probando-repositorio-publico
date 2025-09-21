package org.example.apprrhh.salidaEmpleado.adapters.out;

import org.example.apprrhh.salidaEmpleado.domain.SalidaEmpleado;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public interface SalidaEmpleadoJpaRepository extends JpaRepository<SalidaEmpleado,Long> {
    Page<SalidaEmpleado> findByEmpleado_IdEmpleado(Long idEmpleado, Pageable pageable);

    Page<SalidaEmpleado> findByFechaBetween(LocalDate desde, LocalDate hasta, Pageable pageable);

    @Query("""
        SELECT s FROM SalidaEmpleado s
        WHERE s.autorizadoPor.idUsuario = :idUsuario
    """)
    Page<SalidaEmpleado> findByAutorizadoPor(@Param("idUsuario") Long idUsuario, Pageable pageable);

    @Query("""
        SELECT COUNT(s) FROM SalidaEmpleado s
        WHERE s.empleado.idEmpleado = :idEmpleado\s
        AND s.fecha BETWEEN :desde AND :hasta
       \s""")
    Long contarSalidasPorEmpleado(@Param("idEmpleado") Long idEmpleado,
                                  @Param("desde") LocalDate desde,
                                  @Param("hasta") LocalDate hasta);
    @Query("""
        SELECT s.autorizadoPor, COUNT(s)\s
        FROM SalidaEmpleado s
        WHERE s.fecha BETWEEN :desde AND :hasta
        GROUP BY s.autorizadoPor
       \s""")
    List<Object[]> consolidadoPorAutorizador(@Param("desde") LocalDate desde,
                                             @Param("hasta") LocalDate hasta);

    @Query("""
    SELECT COUNT(s)\s
    FROM SalidaEmpleado s
    WHERE s.empleado.idEmpleado = :idEmpleado
      AND s.fecha = :fecha
      AND (s.horaInicio < :horaFin AND s.horaFin > :horaInicio)
      AND (:idSalida IS NULL OR s.idSalida <> :idSalida)
""")
    Long contarSolapamientosExcluyendo(
            @Param("idEmpleado") Long idEmpleado,
            @Param("fecha") LocalDate fecha,
            @Param("horaInicio") LocalTime horaInicio,
            @Param("horaFin") LocalTime horaFin,
            @Param("idSalida") Long idSalida
    );
}
