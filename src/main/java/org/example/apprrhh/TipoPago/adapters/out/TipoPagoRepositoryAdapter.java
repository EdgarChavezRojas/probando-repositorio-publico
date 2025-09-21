package org.example.apprrhh.TipoPago.adapters.out;

import org.example.apprrhh.TipoPago.domain.TipoPago;
import org.example.apprrhh.TipoPago.domain.TipoPagoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class TipoPagoRepositoryAdapter implements TipoPagoRepository {
    private final TipoPagoJpaRepository tipoPagoJpaRepository;

    @Override
    public Page<TipoPago> findAll(Pageable pageable) {
        return tipoPagoJpaRepository.findAll(pageable);
    }

    @Override
    public Optional<TipoPago> findById(Long id) {
        return tipoPagoJpaRepository.findById(id);
    }

    @Override
    public TipoPago save(TipoPago tipoPago) {
        return tipoPagoJpaRepository.save(tipoPago);
    }

    @Override
    public void deleteById(Long id) {
        tipoPagoJpaRepository.deleteById(id);
    }
}