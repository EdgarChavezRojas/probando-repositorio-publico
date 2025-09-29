package org.example.apprrhh.notificacion.infrastructure;

import lombok.Getter;

import java.time.LocalDateTime;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Contador de alertas que evita spam de notificaciones mediante throttling inteligente
 */
public class AlertCounter {
    private final AtomicInteger count = new AtomicInteger(0);
    @Getter
    private volatile LocalDateTime lastAlert = LocalDateTime.now().minusHours(2);
    private static final int DEFAULT_THRESHOLD = 5;

    public boolean shouldAlert() {
        return shouldAlert(DEFAULT_THRESHOLD);
    }

    public boolean shouldAlert(int threshold) {
        int currentCount = count.incrementAndGet();
        LocalDateTime now = LocalDateTime.now();

        // Reiniciar contador cada hora
        if (now.isAfter(lastAlert.plusHours(1))) {
            count.set(1);
            lastAlert = now;
            return true;
        }

        // Enviar alerta si se alcanza el threshold
        if (currentCount >= threshold) {
            count.set(0);
            lastAlert = now;
            return true;
        }

        return false;
    }

    public int getCount() {
        return count.get();
    }

}
