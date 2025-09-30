package org.example.apprrhh.documento.domain;

import org.example.apprrhh.documento.application.dto.DocumentoAuditoriaResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;

public interface DocumentoAuditoriaRepositoryPort {


    List<DocumentoAuditoriaResponse> obtenerAuditoriaPorDocumento(Long idDocumento);


    Page<DocumentoAuditoriaResponse> obtenerAuditoriaPorDocumentoConPaginacion(Long idDocumento, Pageable pageable);

    List<DocumentoAuditoriaResponse> obtenerAuditoriaPorFechas(LocalDateTime desde, LocalDateTime hasta);


    List<DocumentoAuditoriaResponse> obtenerAuditoriaPorDocumentoYFechas(
            Long idDocumento, LocalDateTime desde, LocalDateTime hasta);


    List<DocumentoAuditoriaResponse> obtenerAuditoriaPorAccion(String accion);


    List<DocumentoAuditoriaResponse> obtenerAuditoriaPorUsuario(String usuario);
}
