package org.example.apprrhh.tipoIngreso.domain;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

public interface TipoIngresoRepository {
    TipoIngreso save(TipoIngreso entity);
    Optional<TipoIngreso> findById(Long id);
    Page<TipoIngreso> findAll(Pageable pageable);
    void deleteById(Long id);
}
