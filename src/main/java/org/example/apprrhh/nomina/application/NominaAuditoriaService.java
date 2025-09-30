package org.example.apprrhh.nomina.application;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.apprrhh.nomina.application.dto.NominaAuditoriaEvent;
import org.example.apprrhh.nomina.application.dto.NominaAuditoriaResponse;
import org.example.apprrhh.nomina.domain.Nomina;
import org.example.apprrhh.nomina.domain.NominaAuditoria;

import org.example.apprrhh.nomina.domain.NominaAuditoriaRepository;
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
public class NominaAuditoriaService {

    private final NominaAuditoriaRepository auditoriaRepository;
    private final ApplicationEventPublisher eventPublisher;

    @PostConstruct
    public void init() {
        NominaAuditListener.setEventPublisher(eventPublisher);
    }

    /**
     * Maneja eventos de auditoría de forma asíncrona
     * Se ejecuta cuando se publica un NominaAuditoriaEvent
     */
    @EventListener
    @Async
    @Transactional
    public void handleNominaAuditoriaEvent(NominaAuditoriaEvent event) {
        try {
            Nomina nomina = event.nomina();

            NominaAuditoria auditoria = NominaAuditoria.builder()
                    .idNomina(nomina.getIdNomina())
                    .periodo(nomina.getPeriodo())
                    .fechaProceso(nomina.getFechaProceso() != null ? nomina.getFechaProceso().toString() : null)
                    .estado(nomina.getEstado() != null ? nomina.getEstado().name() : null)
                    .idGrupoPlanilla(nomina.getGrupoPlanilla() != null ? nomina.getGrupoPlanilla().getIdGrupoPlanilla() : null)
                    .idTipoPago(nomina.getTipoPago() != null ? nomina.getTipoPago().getIdTipoPago() : null)
                    .idPlantillaPlanilla(nomina.getPlantillaPlanilla() != null ? nomina.getPlantillaPlanilla().getIdPlantillaPlanilla() : null)
                    .idFlujoAprobacion(nomina.getFlujoAprobacion() != null ? nomina.getFlujoAprobacion().getIdFlujoAprobacion() : null)
                    .build();

            auditoria.setEstadoAnterior(event.estadoAnterior());
            auditoria.setEstadoActual(event.estadoActual());
            auditoria.setAccion(event.accion());

            auditoriaRepository.save(auditoria);
            log.info("Auditoría {} registrada para nomina ID: {}", event.accion(), nomina.getIdNomina());
        } catch (Exception e) {
            log.error("Error al procesar evento de auditoría para nomina ID: {}, Error: {}",
                     event.nomina().getIdNomina(), e.getMessage());
        }
    }

    // ==================== SERVICE METHODS ====================

    @Transactional(readOnly = true)
    public List<NominaAuditoriaResponse> obtenerAuditoriaPorNomina(Long idNomina) {
        log.info("Obteniendo historial de auditoría para nomina ID: {}", idNomina);
        return auditoriaRepository.obtenerAuditoriaPorNomina(idNomina);
    }

    @Transactional(readOnly = true)
    public Page<NominaAuditoriaResponse> obtenerAuditoriaPorNominaConPaginacion(Long idNomina, Pageable pageable) {
        log.info("Obteniendo historial paginado de auditoría para nomina ID: {}", idNomina);
        return auditoriaRepository.obtenerAuditoriaPorNominaConPaginacion(idNomina, pageable);
    }

    @Transactional(readOnly = true)
    public List<NominaAuditoriaResponse> obtenerAuditoriaPorFechas(LocalDateTime desde, LocalDateTime hasta) {
        log.info("Obteniendo auditoría de nominas desde {} hasta {}", desde, hasta);
        return auditoriaRepository.obtenerAuditoriaPorFechas(desde, hasta);
    }

    @Transactional(readOnly = true)
    public List<NominaAuditoriaResponse> obtenerAuditoriaPorNominaYFechas(
            Long idNomina, LocalDateTime desde, LocalDateTime hasta) {
        log.info("Obteniendo auditoría para nomina ID: {} desde {} hasta {}", idNomina, desde, hasta);
        return auditoriaRepository.obtenerAuditoriaPorNominaYFechas(idNomina, desde, hasta);
    }

    @Transactional(readOnly = true)
    public List<NominaAuditoriaResponse> obtenerAuditoriaPorAccion(String accion) {
        log.info("Obteniendo auditoría de nominas por acción: {}", accion);
        return auditoriaRepository.obtenerAuditoriaPorAccion(accion);
    }

    @Transactional(readOnly = true)
    public List<NominaAuditoriaResponse> obtenerAuditoriaPorUsuario(String usuario) {
        log.info("Obteniendo auditoría de nominas por usuario: {}", usuario);
        return auditoriaRepository.obtenerAuditoriaPorUsuario(usuario);
    }
}
