package org.example.apprrhh.justificacion.adapters.out;

import lombok.RequiredArgsConstructor;
import org.example.apprrhh.justificacion.domain.EstadoJustificacion;
import org.example.apprrhh.justificacion.domain.Justificacion;
import org.example.apprrhh.justificacion.domain.JustificacionRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;


import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class JustificacionRepositoryAdapter implements JustificacionRepository {

    private final JustificacionJpaRepository jpaRepository;

    @Override
    public Justificacion save(Justificacion justificacion) {
        return jpaRepository.save(justificacion);
    }

    @Override
    public Optional<Justificacion> findById(Long id) {
        return jpaRepository.findById(id);
    }

    @Override
    public Page<Justificacion> findByEmpleado(Long idEmpleado, Pageable pageable) {
        return jpaRepository.findByEmpleado_IdEmpleado(idEmpleado, pageable);
    }

    @Override
    public Page<Justificacion> findByEstado(EstadoJustificacion estado, Pageable pageable) {
        return jpaRepository.findByEstado(estado, pageable);
    }

    @Override
    public void deleteById(Long id) {
        jpaRepository.deleteById(id);
    }

    @Override
    public Page<Justificacion> findByEmpleadoAndEstado(Long idEmpleado, EstadoJustificacion estado, Pageable pageable) {
        return jpaRepository.findByEmpleado_IdEmpleadoAndEstado(idEmpleado, estado, pageable);
    }

    @Override
    public Page<Justificacion> findAll(Pageable pageable) {
        return jpaRepository.findAll(pageable);
    }
}