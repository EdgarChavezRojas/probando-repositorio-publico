package org.example.apprrhh.excepcionHorario.adapters.out;


import lombok.RequiredArgsConstructor;
import org.example.apprrhh.excepcionHorario.domain.ExcepcionHorario;
import org.example.apprrhh.excepcionHorario.domain.ExcepcionHorarioRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class ExcepcionHorarioRepositoryAdapter implements ExcepcionHorarioRepository {

    private final ExcepcionHorarioJpaRepositorty jpa;

    @Override
    public ExcepcionHorario save(ExcepcionHorario exc) {
        return jpa.save(exc);
    }

    @Override
    public Optional<ExcepcionHorario> findById(Long id) {
        return jpa.findById(id);
    }

    @Override
    public Page<ExcepcionHorario> findAll(Pageable pageable) {
        return jpa.findAll(pageable);
    }

    @Override
    public void deleteById(Long id) {
        jpa.deleteById(id);
    }
}