package org.example.apprrhh.asientoContable.adapters.out;

import lombok.RequiredArgsConstructor;
import org.example.apprrhh.asientoContable.domain.AsientoContable;
import org.example.apprrhh.asientoContable.domain.AsientoContableRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class AsientoContableRepositoryAdapter implements AsientoContableRepository {
    private final AsientoContableJpaRepository jpa;

    @Override
    public AsientoContable save(AsientoContable asiento) {
        return jpa.save(asiento);
    }

    @Override
    public Optional<AsientoContable> findById(Long id) {
        return jpa.findById(id);
    }

    @Override
    public void deleteById(Long id) {
        jpa.deleteById(id);
    }

    @Override
    public Page<AsientoContable> findByComprobante(Long idComprobante, Pageable pageable) {
        return jpa.findByComprobante_IdComprobante(idComprobante, pageable);
    }

    @Override
    public Page<AsientoContable> findAllByComprobante(Long idComprobante, Pageable pageable) {
        return jpa.findByComprobante_IdComprobanteOrderByIdAsientoContableAsc(idComprobante, pageable);
    }

    @Override
    public Page<AsientoContable> findAll(Pageable pageable) {
        return jpa.findAll(pageable);
    }
}
