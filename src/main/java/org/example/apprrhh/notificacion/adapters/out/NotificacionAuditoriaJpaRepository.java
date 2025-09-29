package org.example.apprrhh.notificacion.adapters.out;

import org.example.apprrhh.notificacion.domain.AccionAuditoria;
import org.example.apprrhh.notificacion.domain.NotificacionAuditoria;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface NotificacionAuditoriaJpaRepository  extends JpaRepository<NotificacionAuditoria,Long> {
    Page<NotificacionAuditoria> findByIdNotificacion(Long idNotificacion, Pageable pageable);
    Page<NotificacionAuditoria> findByUsuarioId(Long idUsuario, Pageable pageable);
    Page<NotificacionAuditoria> findByAccion(AccionAuditoria accion, Pageable pageable);
    List<NotificacionAuditoria> findByFechaAuditoriaBetween(LocalDateTime inicio, LocalDateTime fin);
    long countByAccionAndFechaAuditoria(AccionAuditoria accion, LocalDateTime fecha);
}
