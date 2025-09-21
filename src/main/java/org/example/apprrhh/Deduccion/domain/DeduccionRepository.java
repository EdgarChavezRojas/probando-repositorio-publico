package org.example.apprrhh.Deduccion.domain;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

public interface DeduccionRepository {
    Page<Deduccion> findAll(Pageable pageable);
    Optional<Deduccion> findById(Long id);
    Deduccion save(Deduccion deduccion);
    void deleteById(Long id);
}
