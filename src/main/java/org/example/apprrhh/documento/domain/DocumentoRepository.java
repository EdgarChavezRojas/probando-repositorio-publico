package org.example.apprrhh.documento.domain;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;

public interface DocumentoRepository {
    Documento save(Documento documento);
    Optional<Documento> findById(Long idDocumento);
    void deleteById(Long idDocumento);
    Page<Documento> findAll(Pageable pageable);
    Page<Documento> findByEmpleado(Long idEmpleado, Pageable pageable);
    Page<Documento> findByTipo(TipoDocumento tipo, Pageable pageable);
}
