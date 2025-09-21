package org.example.apprrhh.Deduccion.adapters.out;

import lombok.RequiredArgsConstructor;
import org.example.apprrhh.Deduccion.domain.Deduccion;
import org.example.apprrhh.Deduccion.domain.DeduccionRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class DeduccionRepositoryAdapter implements DeduccionRepository {
    private final DeduccionJpaRepository deduccionJpaRepository;

    @Override
    public Page<Deduccion> findAll(Pageable pageable) {
        return deduccionJpaRepository.findAll(pageable);
    }

    @Override
    public Optional<Deduccion> findById(Long id) {
        return deduccionJpaRepository.findById(id);
    }

    @Override
    public Deduccion save(Deduccion deduccion) {
        return deduccionJpaRepository.save(deduccion);
    }

    @Override
    public void deleteById(Long id) {
        deduccionJpaRepository.deleteById(id);
    }
}