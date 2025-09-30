package org.example.apprrhh.solicitud.application;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.apprrhh.solicitud.application.dto.SolicitudAuditoriaResponse;
import org.example.apprrhh.solicitud.application.dto.SolicitudAuditoriaEvent;
import org.example.apprrhh.solicitud.domain.Solicitud;
import org.example.apprrhh.solicitud.domain.SolicitudAuditoria;
import org.example.apprrhh.solicitud.adapters.out.SolicitudAuditoriaJpaRepository;
import org.example.apprrhh.solicitud.domain.SolicitudAuditoriaRepository;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.event.EventListener;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.annotation.PostConstruct;
import java.time.LocalDateTime;
import java.util.List;


@Slf4j
@Service
@RequiredArgsConstructor
public class SolicitudAuditoriaService {

    private final SolicitudAuditoriaJpaRepository jpaRepository;
    private final SolicitudAuditoriaRepository auditoriaRepositoryPort;
    private final ApplicationEventPublisher eventPublisher;

    @PostConstruct
    public void init() {
        SolicitudAuditListener.setEventPublisher(eventPublisher);
    }

    /**
     * Maneja eventos de auditoría de forma asíncrona
     * Se ejecuta cuando se publica un SolicitudAuditoriaEvent
     */
    @EventListener
    @Async
    @Transactional
    public void handleSolicitudAuditoriaEvent(SolicitudAuditoriaEvent event) {
        try {
            Solicitud solicitud = event.solicitud();

            SolicitudAuditoria auditoria = SolicitudAuditoria.builder()
                    .idSolicitud(solicitud.getIdSolicitud())
                    .idEmpleado(solicitud.getEmpleado() != null ? solicitud.getEmpleado().getIdEmpleado() : null)
                    .tipo(solicitud.getTipo() != null ? solicitud.getTipo().name() : null)
                    .fechaSolicitud(solicitud.getFechaSolicitud() != null ? solicitud.getFechaSolicitud().toString() : null)
                    .desde(solicitud.getDesde() != null ? solicitud.getDesde().toString() : null)
                    .hasta(solicitud.getHasta() != null ? solicitud.getHasta().toString() : null)
                    .estado(solicitud.getEstado() != null ? solicitud.getEstado().name() : null)
                    .motivo(solicitud.getMotivo())
                    .build();

            auditoria.setEstadoAnterior(event.estadoAnterior());
            auditoria.setEstadoActual(event.estadoActual());
            auditoria.setAccion(event.accion());

            jpaRepository.save(auditoria);
            log.info("Auditoría {} registrada para solicitud ID: {}", event.accion(), solicitud.getIdSolicitud());
        } catch (Exception e) {
            log.error("Error al procesar evento de auditoría para solicitud ID: {}, Error: {}",
                     event.solicitud().getIdSolicitud(), e.getMessage());
        }
    }


    @Transactional(readOnly = true)
    public List<SolicitudAuditoriaResponse> obtenerAuditoriaPorSolicitud(Long idSolicitud) {
        log.info("Obteniendo historial de auditoría para solicitud ID: {}", idSolicitud);
        return auditoriaRepositoryPort.obtenerAuditoriaPorSolicitud(idSolicitud);
    }

    @Transactional(readOnly = true)
    public Page<SolicitudAuditoriaResponse> obtenerAuditoriaPorSolicitudConPaginacion(Long idSolicitud, Pageable pageable) {
        log.info("Obteniendo historial paginado de auditoría para solicitud ID: {}", idSolicitud);
        return auditoriaRepositoryPort.obtenerAuditoriaPorSolicitudConPaginacion(idSolicitud, pageable);
    }

    @Transactional(readOnly = true)
    public List<SolicitudAuditoriaResponse> obtenerAuditoriaPorFechas(LocalDateTime desde, LocalDateTime hasta) {
        log.info("Obteniendo auditoría de solicitudes desde {} hasta {}", desde, hasta);
        return auditoriaRepositoryPort.obtenerAuditoriaPorFechas(desde, hasta);
    }

    @Transactional(readOnly = true)
    public List<SolicitudAuditoriaResponse> obtenerAuditoriaPorSolicitudYFechas(
            Long idSolicitud, LocalDateTime desde, LocalDateTime hasta) {
        log.info("Obteniendo auditoría para solicitud ID: {} desde {} hasta {}", idSolicitud, desde, hasta);
        return auditoriaRepositoryPort.obtenerAuditoriaPorSolicitudYFechas(idSolicitud, desde, hasta);
    }

    @Transactional(readOnly = true)
    public List<SolicitudAuditoriaResponse> obtenerAuditoriaPorAccion(String accion) {
        log.info("Obteniendo auditoría de solicitudes por acción: {}", accion);
        return auditoriaRepositoryPort.obtenerAuditoriaPorAccion(accion);
    }

    @Transactional(readOnly = true)
    public List<SolicitudAuditoriaResponse> obtenerAuditoriaPorUsuario(String usuario) {
        log.info("Obteniendo auditoría de solicitudes por usuario: {}", usuario);
        return auditoriaRepositoryPort.obtenerAuditoriaPorUsuario(usuario);
    }
}
