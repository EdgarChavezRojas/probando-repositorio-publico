package org.example.apprrhh.tipoContrato.domain;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;


import java.util.List;
import java.util.Optional;

public interface TipoContratoRepository {
    Page<TipoContrato> findAll(Pageable pageable);
    List<TipoContrato> findAll();
    Optional<TipoContrato> findById(Long id);
    TipoContrato save(TipoContrato tipoContrato);
    void deleteById(Long id);
}