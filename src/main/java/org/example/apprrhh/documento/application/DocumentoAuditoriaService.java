package org.example.apprrhh.documento.application;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.apprrhh.documento.application.dto.DocumentoAuditoriaResponse;
import org.example.apprrhh.documento.application.dto.DocumentoAuditoriaEvent;
import org.example.apprrhh.documento.domain.Documento;
import org.example.apprrhh.documento.domain.DocumentoAuditoria;
import org.example.apprrhh.documento.adapters.out.DocumentoAuditoriaJpaRepository;
import org.example.apprrhh.documento.domain.DocumentoAuditoriaRepositoryPort;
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
public class DocumentoAuditoriaService {

    private final DocumentoAuditoriaJpaRepository jpaRepository;
    private final DocumentoAuditoriaRepositoryPort auditoriaRepositoryPort;
    private final ApplicationEventPublisher eventPublisher;

    @PostConstruct
    public void init() {
        DocumentoAuditListener.setEventPublisher(eventPublisher);
    }

    /**
     * Maneja eventos de auditoría de forma asíncrona
     * Se ejecuta cuando se publica un DocumentoAuditoriaEvent
     */
    @EventListener
    @Async
    @Transactional
    public void handleDocumentoAuditoriaEvent(DocumentoAuditoriaEvent event) {
        try {
            Documento documento = event.documento();

            DocumentoAuditoria auditoria = DocumentoAuditoria.builder()
                    .idDocumento(documento.getIdDocumento())
                    .idEmpleado(documento.getEmpleado() != null ? documento.getEmpleado().getIdEmpleado() : null)
                    .tipo(documento.getTipo() != null ? documento.getTipo().name() : null)
                    .ruta(documento.getRuta())
                    .fechaSubida(documento.getFechaSubida() != null ? documento.getFechaSubida().toString() : null)
                    .build();

            auditoria.setEstadoAnterior(event.estadoAnterior());
            auditoria.setEstadoActual(event.estadoActual());
            auditoria.setAccion(event.accion());

            jpaRepository.save(auditoria);
            log.info("Auditoría {} registrada para documento ID: {}", event.accion(), documento.getIdDocumento());
        } catch (Exception e) {
            log.error("Error al procesar evento de auditoría para documento ID: {}, Error: {}",
                     event.documento().getIdDocumento(), e.getMessage());
        }
    }

    // ==================== SERVICE METHODS ====================

    @Transactional(readOnly = true)
    public List<DocumentoAuditoriaResponse> obtenerAuditoriaPorDocumento(Long idDocumento) {
        log.info("Obteniendo historial de auditoría para documento ID: {}", idDocumento);
        return auditoriaRepositoryPort.obtenerAuditoriaPorDocumento(idDocumento);
    }

    @Transactional(readOnly = true)
    public Page<DocumentoAuditoriaResponse> obtenerAuditoriaPorDocumentoConPaginacion(Long idDocumento, Pageable pageable) {
        log.info("Obteniendo historial paginado de auditoría para documento ID: {}", idDocumento);
        return auditoriaRepositoryPort.obtenerAuditoriaPorDocumentoConPaginacion(idDocumento, pageable);
    }

    @Transactional(readOnly = true)
    public List<DocumentoAuditoriaResponse> obtenerAuditoriaPorFechas(LocalDateTime desde, LocalDateTime hasta) {
        log.info("Obteniendo auditoría de documentos desde {} hasta {}", desde, hasta);
        return auditoriaRepositoryPort.obtenerAuditoriaPorFechas(desde, hasta);
    }

    @Transactional(readOnly = true)
    public List<DocumentoAuditoriaResponse> obtenerAuditoriaPorDocumentoYFechas(
            Long idDocumento, LocalDateTime desde, LocalDateTime hasta) {
        log.info("Obteniendo auditoría para documento ID: {} desde {} hasta {}", idDocumento, desde, hasta);
        return auditoriaRepositoryPort.obtenerAuditoriaPorDocumentoYFechas(idDocumento, desde, hasta);
    }

    @Transactional(readOnly = true)
    public List<DocumentoAuditoriaResponse> obtenerAuditoriaPorAccion(String accion) {
        log.info("Obteniendo auditoría de documentos por acción: {}", accion);
        return auditoriaRepositoryPort.obtenerAuditoriaPorAccion(accion);
    }

    @Transactional(readOnly = true)
    public List<DocumentoAuditoriaResponse> obtenerAuditoriaPorUsuario(String usuario) {
        log.info("Obteniendo auditoría de documentos por usuario: {}", usuario);
        return auditoriaRepositoryPort.obtenerAuditoriaPorUsuario(usuario);
    }
}
