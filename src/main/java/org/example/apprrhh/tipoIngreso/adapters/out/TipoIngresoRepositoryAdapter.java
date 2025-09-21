package org.example.apprrhh.tipoIngreso.adapters.out;

import lombok.RequiredArgsConstructor;
import org.example.apprrhh.tipoIngreso.domain.TipoIngreso;
import org.example.apprrhh.tipoIngreso.domain.TipoIngresoRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class TipoIngresoRepositoryAdapter implements TipoIngresoRepository {
    private final TipoIngresoJpaRepository jpa;

    @Override
    public TipoIngreso save(TipoIngreso entity) {
        return jpa.save(entity);
    }

    @Override
    public Optional<TipoIngreso> findById(Long id) {
        return jpa.findById(id);
    }

    @Override
    public Page<TipoIngreso> findAll(Pageable pageable) {
        return jpa.findAll(pageable);
    }

    @Override
    public void deleteById(Long id) {
        jpa.deleteById(id);
    }
}
