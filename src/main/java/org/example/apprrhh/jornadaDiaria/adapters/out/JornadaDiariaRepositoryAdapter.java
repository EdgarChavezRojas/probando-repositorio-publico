package org.example.apprrhh.jornadaDiaria.adapters.out;

import lombok.RequiredArgsConstructor;
import org.example.apprrhh.jornadaDiaria.domain.JornadaDiaria;
import org.example.apprrhh.jornadaDiaria.domain.JornadaDiariaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class JornadaDiariaRepositoryAdapter implements JornadaDiariaRepository {

    private final JornadaDiariaJpaRepository jpa;

    @Override
    public JornadaDiaria save(JornadaDiaria entity) {
        return jpa.save(entity);
    }

    @Override
    public Optional<JornadaDiaria> findById(Long id) {
        return jpa.findById(id);
    }

    @Override
    public Page<JornadaDiaria> findAll(Pageable pageable) {
        return jpa.findAll(pageable);
    }

    @Override
    public void deleteById(Long id) {
        jpa.deleteById(id);
    }

    @Override
    public Optional<JornadaDiaria> findByEmpleadoIdAndFecha(Long idEmpleado, LocalDate fecha) {
        return jpa.findByEmpleado_IdEmpleadoAndFecha(idEmpleado, fecha);
    }

    @Override
    public Page<JornadaDiaria> findByEmpleadoIdAndFechaBetween(Long idEmpleado, LocalDate desde, LocalDate hasta, Pageable pageable) {
        return jpa.findByEmpleado_IdEmpleadoAndFechaBetween(idEmpleado, desde, hasta, pageable);
    }
}