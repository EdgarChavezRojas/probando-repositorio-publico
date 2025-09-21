package org.example.apprrhh.feature.adapters.out;

import org.example.apprrhh.feature.domain.Feature;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FeatureJpaRepository extends JpaRepository<Feature,Long> {
    boolean existsByNombre(String nombre);
}
