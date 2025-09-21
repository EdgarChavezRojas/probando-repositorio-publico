package org.example.apprrhh.tipoEgreso.domain;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

public interface TipoEgresoRepository {
    TipoEgreso save(TipoEgreso entity);
    Optional<TipoEgreso> findById(Long id);
    Page<TipoEgreso> findAll(Pageable pageable);
    void deleteById(Long id);
}
