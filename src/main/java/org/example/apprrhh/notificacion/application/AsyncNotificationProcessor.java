package org.example.apprrhh.notificacion.application;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.apprrhh.notificacion.application.channel.EmailNotificationChannel;
import org.example.apprrhh.notificacion.application.channel.PushNotificationChannel;
import org.example.apprrhh.notificacion.application.channel.InAppNotificationChannel;
import org.example.apprrhh.notificacion.domain.*;
import org.example.apprrhh.notificacion.infrastructure.AlertingService;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class AsyncNotificationProcessor {

    private final NotificacionRepository notiRepo;
    private final NotificacionAuditoriaService auditoriaService;
    private final AlertingService alertingService;
    private final EmailNotificationChannel emailChannel;
    private final PushNotificationChannel pushChannel;
    private final InAppNotificationChannel inAppChannel;

    @Async("notificationTaskExecutor")
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void procesarNotificacionAsync(Long idNotificacion) {
        log.info("[Async] Iniciando despacho asíncrono para notificación id={} en hilo={}",
                 idNotificacion, Thread.currentThread().getName());

        var n = notiRepo.findById(idNotificacion).orElse(null);
        if (n == null) {
            log.warn("[Async] Notificación id={} no encontrada", idNotificacion);
            return;
        }

        try {
            var canal = n.getCanal();
            log.info("[Async] Procesando notificación id={} canal={} empleado={}",
                     n.getIdNotificacion(), canal, n.getEmpleado().getIdEmpleado());

            // Procesar según el canal de notificación
            switch (canal) {
                case EMAIL -> procesarEmailAsync(n, idNotificacion);
                case PUSH -> procesarPushAsync(n, idNotificacion);
                case INAPP -> procesarInAppAsync(n, idNotificacion);
                default -> {
                    log.warn("[Async] Canal {} no soportado en AsyncProcessor", canal);
                    throw new IllegalArgumentException("Canal no soportado: %s".formatted(canal));
                }
            }

        } catch (Exception ex) {
            log.error("[Async] Error procesando notificación id={}: {}", idNotificacion, ex.getMessage(), ex);
            n.setEstado(EstadoNotificacion.FALLIDO);
            notiRepo.save(n);

            // Auditoría y alertas asíncronas
            auditoriaService.registrarEnvioFallido(n.getIdNotificacion(), ex.getMessage());
            alertingService.enviarAlertaFalloNotificacion(
                n.getIdNotificacion(),
                n.getCanal().toString(),
                ex.getMessage(),
                n.getEmpleado().getIdEmpleado()
            );
        }
    }

    /**
     * Procesa notificaciones EMAIL de forma asíncrona
     */
    private void procesarEmailAsync(Notificacion n, Long idNotificacion) {
        log.info("[Email-Async] Iniciando procesamiento de email para notificación id={} en hilo={}",
                 idNotificacion, Thread.currentThread().getName());

        long startTime = System.currentTimeMillis();

        emailChannel.enviar(n);

        long duration = System.currentTimeMillis() - startTime;
        log.info("[Email] ✅ ENVIADO EXITOSAMENTE id={} en {}ms", idNotificacion, duration);

        n.setEstado(EstadoNotificacion.ENVIADO);
        notiRepo.save(n);

        // Auditoría asíncrona
        auditoriaService.registrarEnvioExitoso(idNotificacion,
                "Email enviado exitosamente en %dms".formatted(duration));
    }

    /**
     * Procesa notificaciones PUSH de forma asíncrona
     */
    private void procesarPushAsync(Notificacion n, Long idNotificacion) {
        log.info("[Push-Async] Iniciando procesamiento de push para notificación id={} en hilo={}",
                 idNotificacion, Thread.currentThread().getName());

        long startTime = System.currentTimeMillis();

        pushChannel.enviar(n);

        long duration = System.currentTimeMillis() - startTime;
        log.info("[Push] ✅ ENVIADO EXITOSAMENTE id={} en {}ms", idNotificacion, duration);

        n.setEstado(EstadoNotificacion.ENVIADO);
        notiRepo.save(n);

        // Auditoría asíncrona
        auditoriaService.registrarEnvioExitoso(idNotificacion,
                "Push notification enviada exitosamente en %dms".formatted(duration));
    }

    /**
     * Procesa notificaciones IN_APP de forma asíncrona
     */
    private void procesarInAppAsync(Notificacion n, Long idNotificacion) {
        log.info("[InApp-Async] Iniciando procesamiento de in-app para notificación id={} en hilo={}",
                 idNotificacion, Thread.currentThread().getName());

        long startTime = System.currentTimeMillis();

        inAppChannel.enviar(n);

        long duration = System.currentTimeMillis() - startTime;
        log.info("[InApp] ✅ ENVIADO EXITOSAMENTE id={} en {}ms", idNotificacion, duration);

        n.setEstado(EstadoNotificacion.ENVIADO);
        notiRepo.save(n);

        // Auditoría asíncrona
        auditoriaService.registrarEnvioExitoso(idNotificacion,
                "Notificación in-app enviada exitosamente en %dms".formatted(duration));
    }
}
