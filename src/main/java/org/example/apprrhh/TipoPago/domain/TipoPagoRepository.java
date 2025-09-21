package org.example.apprrhh.TipoPago.domain;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

public interface TipoPagoRepository {
    Page<TipoPago> findAll(Pageable pageable);
    Optional<TipoPago> findById(Long id);
    TipoPago save(TipoPago tipoPago);
    void deleteById(Long id);

}
