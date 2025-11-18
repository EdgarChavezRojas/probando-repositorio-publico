package org.example.apprrhh.notificacion.application;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.apprrhh.notificacion.application.dto.RegistrarAuditoriaParams;
import org.example.apprrhh.notificacion.domain.AccionAuditoria;
import org.example.apprrhh.notificacion.domain.NotificacionAuditoria;
import org.example.apprrhh.notificacion.domain.NotificacionAuditoriaRepository;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * Componente "trabajador" asíncrono.
 * Su única responsabilidad es registrar eventos de auditoría en una nueva transacción.
 * Esto elimina la necesidad de auto-inyección en NotificacionAuditoriaService.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class AsyncAuditoriaRecorder {

    private final NotificacionAuditoriaRepository auditoriaRepo;

    @Async("taskExecutor")
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void registrarAuditoria(RegistrarAuditoriaParams params) {
        try {
            var auditoria = NotificacionAuditoria.builder()
                    .idNotificacion(params.idNotificacion())
                    .accion(params.accion())
                    .usuarioId(params.usuarioId())
                    .usuarioEmail(params.usuarioEmail())
                    .ipOrigen(params.ipOrigen())
                    .userAgent(params.userAgent())
                    .detalles(params.detalles())
                    .estadoAnterior(params.estadoAnterior())
                    .estadoNuevo(params.estadoNuevo())
                    .fechaAuditoria(LocalDateTime.now())
                    .build();
            auditoriaRepo.save(auditoria);
            log.info("Auditoría registrada: notificación={}, acción={}, usuario={}",
                    auditoria.getIdNotificacion(), auditoria.getAccion(), auditoria.getUsuarioId());
        } catch (Exception ex) {
            log.error("Error registrando auditoría: notificación={}, acción={}, error={}",
                    params.idNotificacion(), params.accion(), ex.getMessage(), ex);
            // Considerar relanzar una excepción personalizada si se necesita manejo de errores @Async
        }
    }

    @Async("taskExecutor")
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void registrarAuditoriaToken(Long tokenId,
                                        AccionAuditoria accion,
                                        Long usuarioId,
                                        String usuarioEmail,
                                        String ipOrigen,
                                        String userAgent,
                                        String detalles) {
        try {
            var auditoria = NotificacionAuditoria.builder()
                    .idNotificacion(null) // Los tokens no tienen notificación asociada
                    .accion(accion)
                    .usuarioId(usuarioId)
                    .usuarioEmail(usuarioEmail)
                    .ipOrigen(ipOrigen)
                    .userAgent(userAgent)
                    .detalles(String.format("TokenID=%d | %s", tokenId, detalles))
                    .estadoAnterior(null)
                    .estadoNuevo(null)
                    .fechaAuditoria(LocalDateTime.now())
                    .build();

            auditoriaRepo.save(auditoria);
            log.info("Auditoría de token registrada: tokenId={}, acción={}, usuario={}",
                    tokenId, accion, usuarioId);
        } catch (Exception ex) {
            log.error("Error registrando auditoría de token: tokenId={}, acción={}, error={}",
                    tokenId, accion, ex.getMessage(), ex);
        }
    }
}