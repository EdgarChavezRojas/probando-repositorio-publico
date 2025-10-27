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

    Page<EmpleadoFeature> findByEmpleadoId(Long idEmpleado, Pageable pageable);
    Page<EmpleadoFeature> findByFeatureId(Long idFeature, Pageable pageable);
    Optional<EmpleadoFeature> findLatestByEmpleadoIdAndFeatureId(Long idEmpleado, Long idFeature);
    Page<EmpleadoFeature> findByEmpleadoIdAndTimestampBetween(Long idEmpleado, LocalDateTime desde, LocalDateTime hasta, Pageable pageable);
}
