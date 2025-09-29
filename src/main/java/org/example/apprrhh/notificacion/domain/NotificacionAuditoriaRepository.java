package org.example.apprrhh.notificacion.domain;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.time.LocalDateTime;
import java.util.List;

public interface NotificacionAuditoriaRepository {
    NotificacionAuditoria save(NotificacionAuditoria auditoria);
    Page<NotificacionAuditoria> findByIdNotificacion(Long idNotificacion, Pageable pageable);
    Page<NotificacionAuditoria> findByUsuarioId(Long usuarioId, Pageable pageable);
    Page<NotificacionAuditoria> findByAccion(AccionAuditoria accion, Pageable pageable);
    List<NotificacionAuditoria> findByFechaAuditoriaBetween(LocalDateTime inicio, LocalDateTime fin);
    long countByAccionAndFechaAuditoriaAfter(AccionAuditoria accion, LocalDateTime fecha);
}
