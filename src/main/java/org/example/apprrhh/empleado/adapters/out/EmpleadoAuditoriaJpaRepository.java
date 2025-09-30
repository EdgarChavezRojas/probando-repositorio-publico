package org.example.apprrhh.empleado.adapters.out;

import org.example.apprrhh.empleado.domain.EmpleadoAuditoria;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Repositorio para auditoría de Empleado
 * Proporciona operaciones de consulta para el historial de cambios
 */
public interface EmpleadoAuditoriaJpaRepository extends JpaRepository<EmpleadoAuditoria, Long> {


    List<EmpleadoAuditoria> findByIdEmpleadoOrderByFechaAuditoriaDesc(Long idEmpleado);
    Page<EmpleadoAuditoria> findByIdEmpleadoOrderByFechaAuditoriaDesc(Long idEmpleado, Pageable pageable);

    @Query("SELECT ea FROM EmpleadoAuditoria ea WHERE ea.fechaAuditoria BETWEEN :desde AND :hasta ORDER BY ea.fechaAuditoria DESC")
    List<EmpleadoAuditoria> findByFechaAuditoriaBetween(@Param("desde") LocalDateTime desde, @Param("hasta") LocalDateTime hasta);

    List<EmpleadoAuditoria> findByAccionOrderByFechaAuditoriaDesc(String accion);

    List<EmpleadoAuditoria> findByUsuarioAuditoriaOrderByFechaAuditoriaDesc(String usuarioAuditoria);

    @Query("SELECT ea FROM EmpleadoAuditoria ea WHERE ea.idEmpleado = :idEmpleado AND ea.fechaAuditoria BETWEEN :desde AND :hasta ORDER BY ea.fechaAuditoria DESC")
    List<EmpleadoAuditoria> findByIdEmpleadoAndFechaAuditoriaBetween(
            @Param("idEmpleado") Long idEmpleado,
            @Param("desde") LocalDateTime desde,
            @Param("hasta") LocalDateTime hasta
    );
}
