package org.example.apprrhh.notificacion.application.event;

import lombok.RequiredArgsConstructor;
import org.example.apprrhh.notificacion.application.NotificacionService;
import org.example.apprrhh.notificacion.application.dto.EnviarNotificacionRequest;
import org.example.apprrhh.notificacion.domain.CanalNotificacion;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class NominaEstadoListener {

    private final NotificacionService noti;

    private static final String NOMINA_BORRADOR = "Nómina en borrador";
    private static final String NOMINA_PENDIENTE = "Nómina pendiente";
    private static final String NOMINA_APROBADA = "Nómina aprobada";
    private static final String NOMINA_CONTABILIZADA = "Nómina contabilizada";
    private static final String NOMINA_REVERTIDA = "Nómina revertida";
    private static final String MSG_BORRADOR = "Se creó borrador de nómina para el período %s.";
    private static final String MSG_PENDIENTE = "La nómina del período %s está pendiente.";
    private static final String MSG_APROBADA = "La nómina del período %s fue aprobada.";
    private static final String MSG_CONTABILIZADA = "La nómina del período %s fue contabilizada.";
    private static final String MSG_REVERTIDA = "La nómina del período %s fue revertida.";

    @Async
    @EventListener
    public void onCambioEstado(NominaEstadoEvent ev) {
        String titulo = switch (ev.estado()) {
            case BORRADOR -> NOMINA_BORRADOR;
            case PENDIENTE -> NOMINA_PENDIENTE;
            case APROBADA -> NOMINA_APROBADA;
            case CONTABILIZADA -> NOMINA_CONTABILIZADA;
            case REVERTIDA -> NOMINA_REVERTIDA;
        };
        String msg = switch (ev.estado()) {
            case BORRADOR -> MSG_BORRADOR.formatted(ev.periodo());
            case PENDIENTE -> MSG_PENDIENTE.formatted(ev.periodo());
            case APROBADA -> MSG_APROBADA.formatted(ev.periodo());
            case CONTABILIZADA -> MSG_CONTABILIZADA.formatted(ev.periodo());
            case REVERTIDA -> MSG_REVERTIDA.formatted(ev.periodo());
        };
        noti.enviar(new EnviarNotificacionRequest(ev.idEmpleado(), CanalNotificacion.PUSH, titulo, msg, null));
    }
}
