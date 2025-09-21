package org.example.apprrhh.tipoEgreso.adapters.out;

import lombok.RequiredArgsConstructor;
import org.example.apprrhh.tipoEgreso.domain.TipoEgreso;
import org.example.apprrhh.tipoEgreso.domain.TipoEgresoRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class TipoEgresoRepositoryAdapter implements TipoEgresoRepository {

    private final TipoEgresoJpaRepository jpa;

    @Override
    public TipoEgreso save(TipoEgreso entity) {
        return jpa.save(entity);
    }

    @Override
    public Optional<TipoEgreso> findById(Long id) {
        return jpa.findById(id);
    }

    @Override
    public Page<TipoEgreso> findAll(Pageable pageable) {
        return jpa.findAll(pageable);
    }

    @Override
    public void deleteById(Long id) {
        jpa.deleteById(id);
    }
}