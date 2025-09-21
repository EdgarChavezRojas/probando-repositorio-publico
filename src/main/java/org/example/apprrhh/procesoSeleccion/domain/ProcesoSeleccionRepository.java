package org.example.apprrhh.procesoSeleccion.domain;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

public interface ProcesoSeleccionRepository {
    ProcesoSeleccion save(ProcesoSeleccion entity);
    Optional<ProcesoSeleccion> findById(Long id);
    Page<ProcesoSeleccion> findAll(Pageable pageable);
    void deleteById(Long id);
}
