package org.example.apprrhh.plantillaBoleta.adapters.out;

import lombok.RequiredArgsConstructor;
import org.example.apprrhh.plantillaBoleta.domain.PlantillaBoleta;
import org.example.apprrhh.plantillaBoleta.domain.PlantillaBoletaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class PlantillaBoletaRepositoryAdapter implements PlantillaBoletaRepository {

    private final PlantillaBoletaJpaRepository jpa;

    @Override
    public PlantillaBoleta save(PlantillaBoleta plantillaBoleta) {
        return jpa.save(plantillaBoleta);
    }

    @Override
    public Optional<PlantillaBoleta> findById(Long id) {
        return jpa.findById(id);
    }

    @Override
    public Page<PlantillaBoleta> findAll(Pageable pageable) {
        return jpa.findAll(pageable);
    }

    @Override
    public void delete(Long id) {
        jpa.deleteById(id);
    }
}