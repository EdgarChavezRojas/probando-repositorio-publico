package org.example.apprrhh.documento.adapters.out;

import lombok.RequiredArgsConstructor;
import org.example.apprrhh.documento.domain.Documento;
import org.example.apprrhh.documento.domain.DocumentoRepository;
import org.example.apprrhh.documento.domain.TipoDocumento;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class DocumentoRepositoryAdapter implements DocumentoRepository {

    private final DocumentoJpaRepository jpa;

    @Override
    public Documento save(Documento documento) {
        return jpa.save(documento);
    }

    @Override
    public Optional<Documento> findById(Long idDocumento) {
        return jpa.findById(idDocumento);
    }

    @Override
    public void deleteById(Long idDocumento) {
        jpa.deleteById(idDocumento);
    }

    @Override
    public Page<Documento> findAll(Pageable pageable) {
        return jpa.findAll(pageable);
    }

    @Override
    public Page<Documento> findByEmpleado(Long idEmpleado, Pageable pageable) {
        return jpa.findByEmpleado_IdEmpleado(idEmpleado, pageable);
    }

    @Override
    public Page<Documento> findByTipo(TipoDocumento tipo, Pageable pageable) {
        return jpa.findByTipo(tipo, pageable);
    }
}