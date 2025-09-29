package org.example.apprrhh.notificacion.adapters.out;

import lombok.RequiredArgsConstructor;
import org.example.apprrhh.notificacion.domain.AccionAuditoria;
import org.example.apprrhh.notificacion.domain.NotificacionAuditoria;
import org.example.apprrhh.notificacion.domain.NotificacionAuditoriaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Component
@RequiredArgsConstructor
public class NotificacionAuditoriaRepositoryAdapter implements NotificacionAuditoriaRepository {
    
    private final NotificacionAuditoriaJpaRepository notificacionAuditoriaJpaRepository;
    @Override
    public NotificacionAuditoria save(NotificacionAuditoria auditoria) {
        return notificacionAuditoriaJpaRepository.save(auditoria);
    }

    @Override
    public Page<NotificacionAuditoria> findByIdNotificacion(Long idNotificacion, Pageable pageable) {
        return notificacionAuditoriaJpaRepository.findByIdNotificacion(idNotificacion, pageable);
    }

    @Override
    public Page<NotificacionAuditoria> findByUsuarioId(Long usuarioId, Pageable pageable) {
        return notificacionAuditoriaJpaRepository.findByUsuarioId(usuarioId, pageable);
    }

    @Override
    public Page<NotificacionAuditoria> findByAccion(AccionAuditoria accion, Pageable pageable) {
        return notificacionAuditoriaJpaRepository.findByAccion(accion, pageable);
    }

    @Override
    public List<NotificacionAuditoria> findByFechaAuditoriaBetween(LocalDateTime inicio, LocalDateTime fin) {
        return notificacionAuditoriaJpaRepository.findByFechaAuditoriaBetween(inicio, fin);
    }

    @Override
    public long countByAccionAndFechaAuditoriaAfter(AccionAuditoria accion, LocalDateTime fecha) {
        return notificacionAuditoriaJpaRepository.countByAccionAndFechaAuditoria(accion, fecha);
    }
}
