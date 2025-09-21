package org.example.apprrhh.plantillaPlanilla.adapters.out;

import lombok.RequiredArgsConstructor;
import org.example.apprrhh.plantillaPlanilla.domain.PlantillaPlanilla;
import org.example.apprrhh.plantillaPlanilla.domain.PlantillaPlanillaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class PlantillaPlanillaRepositoryAdapter implements PlantillaPlanillaRepository {

    private final PlantillaPlanillaJpaRepository jpa;

    @Override
    public PlantillaPlanilla save(PlantillaPlanilla plantilla) {
        return jpa.save(plantilla);
    }

    @Override
    public Optional<PlantillaPlanilla> findById(Long id) {
        return jpa.findById(id);
    }

    @Override
    public Page<PlantillaPlanilla> findAll(Pageable pageable) {
        return jpa.findAll(pageable);
    }

    @Override
    public void delete(PlantillaPlanilla plantilla) {
        jpa.delete(plantilla);
    }

}
