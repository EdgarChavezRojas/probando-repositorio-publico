package org.example.apprrhh.empleadoFeature.adapters.out;

import lombok.RequiredArgsConstructor;
import org.example.apprrhh.empleadoFeature.domain.EmpleadoFeature;
import org.example.apprrhh.empleadoFeature.domain.EmpleadoFeatureId;
import org.example.apprrhh.empleadoFeature.domain.EmpleadoFeatureRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Optional;

@RequiredArgsConstructor
@Component
public class EmpleadoFeatureRepositoryAdapter implements EmpleadoFeatureRepository {

    private final EmpleadoFeatureJpaRepository jpa;

    @Override
    public EmpleadoFeature save(EmpleadoFeature entity) { return jpa.save(entity); }

    @Override
    public Optional<EmpleadoFeature> findById(EmpleadoFeatureId id) { return jpa.findById(id); }

    @Override
    public void deleteById(EmpleadoFeatureId id) { jpa.deleteById(id); }

    @Override
    public Page<EmpleadoFeature> findAll(Pageable pageable) { return jpa.findAll(pageable); }

    @Override
    public Page<EmpleadoFeature> findById_IdEmpleado(Long idEmpleado, Pageable pageable) { return jpa.findByEmpleado_IdEmpleado(idEmpleado, pageable); }

    @Override
    public Page<EmpleadoFeature> findById_IdFeature(Long idFeature, Pageable pageable) { return jpa.findByFeature_IdFeature(idFeature, pageable); }

    @Override
    public Optional<EmpleadoFeature> findTopById_IdEmpleadoAndId_IdFeatureOrderByTsDesc(Long idEmpleado, Long idFeature) {
        return jpa.findTopByEmpleado_IdEmpleadoAndFeature_IdFeatureOrderByTsDesc(idEmpleado, idFeature);
    }

    @Override
    public Page<EmpleadoFeature> findById_IdEmpleadoAndTsBetween(Long idEmpleado, LocalDateTime desde, LocalDateTime hasta, Pageable pageable) {
        return jpa.findByEmpleado_IdEmpleadoAndTsBetween(idEmpleado, desde, hasta, pageable);
    }
}