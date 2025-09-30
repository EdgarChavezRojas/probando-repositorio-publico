package org.example.apprrhh.solicitud.adapters.out;

import org.example.apprrhh.solicitud.domain.SolicitudAuditoria;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Repositorio JPA para auditoría de Solicitud
 * Proporciona operaciones de consulta para el historial de cambios
 */
@Repository
public interface SolicitudAuditoriaJpaRepository extends JpaRepository<SolicitudAuditoria, Long> {

    /**
     * Busca auditoría por ID de solicitud ordenada por fecha
     */
    List<SolicitudAuditoria> findByIdSolicitudOrderByFechaAuditoriaDesc(Long idSolicitud);

    /**
     * Busca auditoría por ID de solicitud con paginación
     */
    Page<SolicitudAuditoria> findByIdSolicitudOrderByFechaAuditoriaDesc(Long idSolicitud, Pageable pageable);

    /**
     * Busca auditoría por rango de fechas
     */
    @Query("SELECT sa FROM SolicitudAuditoria sa WHERE sa.fechaAuditoria BETWEEN :desde AND :hasta ORDER BY sa.fechaAuditoria DESC")
    List<SolicitudAuditoria> findByFechaAuditoriaBetween(@Param("desde") LocalDateTime desde, @Param("hasta") LocalDateTime hasta);

    /**
     * Busca auditoría por acción específica
     */
    List<SolicitudAuditoria> findByAccionOrderByFechaAuditoriaDesc(String accion);

    /**
     * Busca auditoría por usuario
     */
    List<SolicitudAuditoria> findByUsuarioAuditoriaOrderByFechaAuditoriaDesc(String usuarioAuditoria);

    /**
     * Busca auditoría por ID de solicitud y rango de fechas
     */
    @Query("SELECT sa FROM SolicitudAuditoria sa WHERE sa.idSolicitud = :idSolicitud AND sa.fechaAuditoria BETWEEN :desde AND :hasta ORDER BY sa.fechaAuditoria DESC")
    List<SolicitudAuditoria> findByIdSolicitudAndFechaAuditoriaBetween(
            @Param("idSolicitud") Long idSolicitud,
            @Param("desde") LocalDateTime desde,
            @Param("hasta") LocalDateTime hasta
    );
}
