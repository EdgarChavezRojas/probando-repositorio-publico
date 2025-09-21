package org.example.apprrhh.feature.domain;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

public interface FeatureRepository {
    Feature save(Feature feature);
    Optional<Feature> findById(Long id);
    Page<Feature> findAll(Pageable pageable);
    void deleteById(Long id);
    boolean existsByNombre(String nombre);
}
