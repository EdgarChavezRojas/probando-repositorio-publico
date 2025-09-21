package org.example.apprrhh.plantillaPlanilla.domain;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

public interface PlantillaPlanillaRepository {
    PlantillaPlanilla save(PlantillaPlanilla plantilla);
    Optional<PlantillaPlanilla> findById(Long id);
    Page<PlantillaPlanilla> findAll(Pageable pageable);
    void delete(PlantillaPlanilla plantilla);

}
