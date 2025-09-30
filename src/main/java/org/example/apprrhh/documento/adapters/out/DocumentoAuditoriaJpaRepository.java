package org.example.apprrhh.documento.adapters.out;

import org.example.apprrhh.documento.domain.DocumentoAuditoria;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Repositorio JPA para auditoría de Documento
 * Proporciona operaciones de consulta para el historial de cambios
 */
@Repository
public interface DocumentoAuditoriaJpaRepository extends JpaRepository<DocumentoAuditoria, Long> {

    /**
     * Busca auditoría por ID de documento ordenada por fecha
     */
    List<DocumentoAuditoria> findByIdDocumentoOrderByFechaAuditoriaDesc(Long idDocumento);

    /**
     * Busca auditoría por ID de documento con paginación
     */
    Page<DocumentoAuditoria> findByIdDocumentoOrderByFechaAuditoriaDesc(Long idDocumento, Pageable pageable);

    /**
     * Busca auditoría por rango de fechas
     */
    @Query("SELECT da FROM DocumentoAuditoria da WHERE da.fechaAuditoria BETWEEN :desde AND :hasta ORDER BY da.fechaAuditoria DESC")
    List<DocumentoAuditoria> findByFechaAuditoriaBetween(@Param("desde") LocalDateTime desde, @Param("hasta") LocalDateTime hasta);

    /**
     * Busca auditoría por acción específica
     */
    List<DocumentoAuditoria> findByAccionOrderByFechaAuditoriaDesc(String accion);

    /**
     * Busca auditoría por usuario
     */
    List<DocumentoAuditoria> findByUsuarioAuditoriaOrderByFechaAuditoriaDesc(String usuarioAuditoria);

    /**
     * Busca auditoría por ID de documento y rango de fechas
     */
    @Query("SELECT da FROM DocumentoAuditoria da WHERE da.idDocumento = :idDocumento AND da.fechaAuditoria BETWEEN :desde AND :hasta ORDER BY da.fechaAuditoria DESC")
    List<DocumentoAuditoria> findByIdDocumentoAndFechaAuditoriaBetween(
            @Param("idDocumento") Long idDocumento,
            @Param("desde") LocalDateTime desde,
            @Param("hasta") LocalDateTime hasta
    );
}
