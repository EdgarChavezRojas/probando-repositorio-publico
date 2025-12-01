package org.example.apprrhh.tipoContrato.adapters.out;

import lombok.RequiredArgsConstructor;
import org.example.apprrhh.tipoContrato.domain.TipoContrato;
import org.example.apprrhh.tipoContrato.domain.TipoContratoRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class TipoContratoRepositoryAdapter implements TipoContratoRepository {
    private final TipoContratoJpaRepository tipoContratoJpaRepository;

    @Override
    public Page<TipoContrato> findAll(Pageable pageable) {
        return tipoContratoJpaRepository.findAll(pageable);
    }

    @Override
    public List<TipoContrato> findAll() {
        return tipoContratoJpaRepository.findAll();
    }

    @Override
    public Optional<TipoContrato> findById(Long id) {
        return tipoContratoJpaRepository.findById(id);
    }

    @Override
    public TipoContrato save(TipoContrato tipoContrato) {
        return tipoContratoJpaRepository.save(tipoContrato);
    }

    @Override
    public void deleteById(Long id) {
        tipoContratoJpaRepository.deleteById(id);
    }
}