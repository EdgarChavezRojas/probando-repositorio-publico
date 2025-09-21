package org.example.apprrhh.empleadoFeature.domain;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.Optional;

public interface EmpleadoFeatureRepository {
    EmpleadoFeature save(EmpleadoFeature entity);
    Optional<EmpleadoFeature> findById(EmpleadoFeatureId id);
    void deleteById(EmpleadoFeatureId id);
    Page<EmpleadoFeature> findAll(Pageable pageable);

    Page<EmpleadoFeature> findById_IdEmpleado(Long idEmpleado, Pageable pageable);
    Page<EmpleadoFeature> findById_IdFeature(Long idFeature, Pageable pageable);
    Optional<EmpleadoFeature> findTopById_IdEmpleadoAndId_IdFeatureOrderByTsDesc(Long idEmpleado, Long idFeature);
    Page<EmpleadoFeature> findById_IdEmpleadoAndTsBetween(Long idEmpleado, LocalDateTime desde, LocalDateTime hasta, Pageable pageable);
}
