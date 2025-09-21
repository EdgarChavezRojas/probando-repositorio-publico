package org.example.apprrhh.tipoSalida.adapters.out;

import lombok.RequiredArgsConstructor;
import org.example.apprrhh.tipoSalida.domain.TipoSalida;
import org.example.apprrhh.tipoSalida.domain.TipoSalidaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class TipoSalidaRepositoryAdapter implements TipoSalidaRepository {
    private final TipoSalidaJpaRepository jpa;

    @Override
    public TipoSalida save(TipoSalida entity) {
        return jpa.save(entity);
    }

    @Override
    public Optional<TipoSalida> findById(Long id) {
        return jpa.findById(id);
    }

    @Override
    public Page<TipoSalida> findAll(Pageable pageable) {
        return jpa.findAll(pageable);
    }

    @Override
    public void deleteById(Long id) {
        jpa.deleteById(id);
    }
}
