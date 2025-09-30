package org.example.apprrhh.documento.adapters.out;

import lombok.RequiredArgsConstructor;
import org.example.apprrhh.documento.application.dto.DocumentoAuditoriaResponse;
import org.example.apprrhh.documento.application.mapper.DocumentoAuditoriaMapper;
import org.example.apprrhh.documento.domain.DocumentoAuditoriaRepositoryPort;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;


@Component
@RequiredArgsConstructor
public class DocumentoAuditoriaRepositoryAdapter implements DocumentoAuditoriaRepositoryPort {

    private final DocumentoAuditoriaJpaRepository jpaRepository;
    private final DocumentoAuditoriaMapper mapper;

    @Override
    public List<DocumentoAuditoriaResponse> obtenerAuditoriaPorDocumento(Long idDocumento) {
        return jpaRepository.findByIdDocumentoOrderByFechaAuditoriaDesc(idDocumento)
                .stream()
                .map(mapper::toResponse)
                .toList();
    }

    @Override
    public Page<DocumentoAuditoriaResponse> obtenerAuditoriaPorDocumentoConPaginacion(Long idDocumento, Pageable pageable) {
        return jpaRepository.findByIdDocumentoOrderByFechaAuditoriaDesc(idDocumento, pageable)
                .map(mapper::toResponse);
    }

    @Override
    public List<DocumentoAuditoriaResponse> obtenerAuditoriaPorFechas(LocalDateTime desde, LocalDateTime hasta) {
        return jpaRepository.findByFechaAuditoriaBetween(desde, hasta)
                .stream()
                .map(mapper::toResponse)
                .toList();
    }

    @Override
    public List<DocumentoAuditoriaResponse> obtenerAuditoriaPorDocumentoYFechas(
            Long idDocumento, LocalDateTime desde, LocalDateTime hasta) {
        return jpaRepository.findByIdDocumentoAndFechaAuditoriaBetween(idDocumento, desde, hasta)
                .stream()
                .map(mapper::toResponse)
                .toList();
    }

    @Override
    public List<DocumentoAuditoriaResponse> obtenerAuditoriaPorAccion(String accion) {
        return jpaRepository.findByAccionOrderByFechaAuditoriaDesc(accion)
                .stream()
                .map(mapper::toResponse)
                .toList();
    }

    @Override
    public List<DocumentoAuditoriaResponse> obtenerAuditoriaPorUsuario(String usuario) {
        return jpaRepository.findByUsuarioAuditoriaOrderByFechaAuditoriaDesc(usuario)
                .stream()
                .map(mapper::toResponse)
                .toList();
    }
}
