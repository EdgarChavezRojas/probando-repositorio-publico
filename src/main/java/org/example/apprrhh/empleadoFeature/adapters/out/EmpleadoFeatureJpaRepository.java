package org.example.apprrhh.empleadoFeature.adapters.out;

import org.example.apprrhh.empleadoFeature.domain.EmpleadoFeature;
import org.example.apprrhh.empleadoFeature.domain.EmpleadoFeatureId;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.Optional;

public interface EmpleadoFeatureJpaRepository extends JpaRepository<EmpleadoFeature, EmpleadoFeatureId> {

    Page<EmpleadoFeature> findByEmpleado_IdEmpleado(Long idEmpleado, Pageable pageable);
    Page<EmpleadoFeature> findByFeature_IdFeature(Long idFeature, Pageable pageable);
    Optional<EmpleadoFeature> findTopByEmpleado_IdEmpleadoAndFeature_IdFeatureOrderByTsDesc(Long idEmpleado, Long idFeature);
    Page<EmpleadoFeature> findByEmpleado_IdEmpleadoAndTsBetween(Long idEmpleado, LocalDateTime desde, LocalDateTime hasta, Pageable pageable);
}
