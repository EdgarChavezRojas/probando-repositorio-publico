package org.example.apprrhh.feature.adapters.out;

import lombok.RequiredArgsConstructor;
import org.example.apprrhh.feature.domain.Feature;
import org.example.apprrhh.feature.domain.FeatureRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class FeatureRepositoryAdapter implements FeatureRepository {

    private final FeatureJpaRepository jpa;

    @Override
    public Feature save(Feature feature) {
        return jpa.save(feature);
    }

    @Override
    public Optional<Feature> findById(Long id) {
        return jpa.findById(id);
    }

    @Override
    public Page<Feature> findAll(Pageable pageable) {
        return jpa.findAll(pageable);
    }

    @Override
    public void deleteById(Long id) {
        jpa.deleteById(id);
    }

    @Override
    public boolean existsByNombre(String nombre) {
        return jpa.existsByNombre(nombre);
    }
}