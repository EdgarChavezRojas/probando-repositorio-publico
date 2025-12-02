package org.example.apprrhh.asientoContable.domain;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

public interface AsientoContableRepository {
    AsientoContable save(AsientoContable asiento);

    Optional<AsientoContable> findById(Long id);

    void deleteById(Long id);

    Page<AsientoContable> findByComprobante(Long idComprobante, Pageable pageable);

    Page<AsientoContable> findAllByComprobante(Long idComprobante, Pageable pageable);

    Page<AsientoContable> findAll(Pageable pageable);
}
