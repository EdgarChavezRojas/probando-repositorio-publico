package org.example.apprrhh.notificacion.application.event;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.apprrhh.notificacion.application.AsyncNotificationProcessor;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;
import org.springframework.transaction.event.TransactionPhase;

@Component
@RequiredArgsConstructor
@Slf4j
public class NotificacionCreadaListener {

    private final AsyncNotificationProcessor asyncProcessor;
    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleNotificacionCreada(NotificacionCreadaEvent event) {
        log.info("[Event] Transacción confirmada, iniciando procesamiento asíncrono para notificación id={}",
                 event.idNotificacion());
        asyncProcessor.procesarNotificacionAsync(event.idNotificacion());
    }
}
