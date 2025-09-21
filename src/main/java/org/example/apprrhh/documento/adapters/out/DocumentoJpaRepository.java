package org.example.apprrhh.documento.adapters.out;

import org.example.apprrhh.documento.domain.Documento;
import org.example.apprrhh.documento.domain.TipoDocumento;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DocumentoJpaRepository extends JpaRepository<Documento, Long> {
    Page<Documento> findByEmpleado_IdEmpleado(Long idEmpleado, Pageable pageable);

    Page<Documento> findByTipo(TipoDocumento tipo, Pageable pageable);
}
