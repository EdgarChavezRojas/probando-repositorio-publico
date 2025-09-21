package org.example.apprrhh.entrevista.domain;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

public interface EntrevistaRepository {
    Entrevista save(Entrevista entity);
    Optional<Entrevista> findById(Long id);
    Page<Entrevista> findAll(Pageable pageable);
    void deleteById(Long id);
    boolean existsById(Long id);

    Page<Entrevista> findByProcesoId(Long idProceso, Pageable pageable);
}
