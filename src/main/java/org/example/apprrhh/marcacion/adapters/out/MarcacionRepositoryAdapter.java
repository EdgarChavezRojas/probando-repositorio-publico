package org.example.apprrhh.marcacion.adapters.out;


import lombok.RequiredArgsConstructor;
import org.example.apprrhh.marcacion.domain.Marcacion;
import org.example.apprrhh.marcacion.domain.MarcacionRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class MarcacionRepositoryAdapter implements MarcacionRepository {

    private final MarcacionJpaRepository jpa;

    @Override
    public Marcacion save(Marcacion marcacion) {
        return jpa.save(marcacion);
    }

    @Override
    public Optional<Marcacion> findById(Long id) {
        return jpa.findById(id);
    }

    @Override
    public Page<Marcacion> findAll(Pageable pageable) {
        return jpa.findAll(pageable);
    }

    @Override
    public void deleteById(Long id) {
        jpa.deleteById(id);
    }

    @Override
    public boolean existsById(Long id) {
        return jpa.existsById(id);
    }

    @Override
    public List<Marcacion> findByEmpleadoIdAndFecha(Long idEmpleado, LocalDate fecha) {
        return jpa.findByEmpleado_IdEmpleadoAndFecha(idEmpleado, fecha);
    }

    @Override
    public Page<Marcacion> findByEmpleadoIdAndFechaBetween(Long idEmpleado, LocalDate desde, LocalDate hasta, Pageable pageable) {
        return jpa.findByEmpleado_IdEmpleadoAndFechaBetween(idEmpleado, desde, hasta, pageable);
    }
}