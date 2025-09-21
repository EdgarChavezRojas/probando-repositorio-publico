package org.example.apprrhh.plantillaBoleta.domain;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

public interface PlantillaBoletaRepository {
    PlantillaBoleta save(PlantillaBoleta plantillaBoleta);
    Optional<PlantillaBoleta> findById(Long id);
    Page<PlantillaBoleta> findAll(Pageable pageable);
    void delete(Long id);
}
