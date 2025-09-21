package org.example.apprrhh.notificacion.adapters.out;

import org.example.apprrhh.notificacion.domain.Notificacion;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface NotificacionJpaRepository extends JpaRepository<Notificacion, Long> {

    Page<Notificacion> findByEmpleado_IdEmpleado(Long idEmpleado, Pageable pageable);

    @Query("""
       SELECT n.estado, COUNT(n)
       FROM Notificacion n
       WHERE n.empleado.idEmpleado = :idEmpleado
       GROUP BY n.estado
    """)
    List<Object[]> conteoPorEstado(@Param("idEmpleado") Long idEmpleado);

    @Query("""
        SELECT n FROM Notificacion n
        WHERE n.fechaEnvio BETWEEN :desde AND :hasta
    """)
    Page<Notificacion> findByRangoFechas(@Param("desde") LocalDateTime desde,
                                         @Param("hasta") LocalDateTime hasta,
                                         Pageable pageable);
}