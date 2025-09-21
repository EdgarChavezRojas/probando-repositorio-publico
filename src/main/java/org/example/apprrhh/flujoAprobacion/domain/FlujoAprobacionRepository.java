package org.example.apprrhh.flujoAprobacion.domain;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

public interface FlujoAprobacionRepository {
    FlujoAprobacion save(FlujoAprobacion flujo);
    Optional<FlujoAprobacion> findById(Long id);
    Page<FlujoAprobacion> findAll(Pageable pageable);
    void deleteById(Long id);
}
