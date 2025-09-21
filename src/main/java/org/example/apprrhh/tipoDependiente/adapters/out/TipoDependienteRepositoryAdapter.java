package org.example.apprrhh.tipoDependiente.adapters.out;

import lombok.RequiredArgsConstructor;
import org.example.apprrhh.tipoDependiente.domain.TipoDependiente;
import org.example.apprrhh.tipoDependiente.domain.TipoDependienteRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class TipoDependienteRepositoryAdapter implements TipoDependienteRepository {
    private final TipoDependienteJpaRepository jpa;

    @Override
    public TipoDependiente save(TipoDependiente tipo) {
        return jpa.save(tipo);
    }

    @Override
    public Optional<TipoDependiente> findById(Long id) {
        return jpa.findById(id);
    }

    @Override
    public Optional<TipoDependiente> findByNombre(String nombre) {
        return jpa.findByNombre(nombre);
    }

    @Override
    public Page<TipoDependiente> findAll(Pageable pageable) {
        return jpa.findAll(pageable);
    }

    @Override
    public void deleteById(Long id) {
        jpa.deleteById(id);
    }
}
