package org.example.apprrhh.puesto.adapters.out;

import lombok.RequiredArgsConstructor;
import org.example.apprrhh.puesto.domain.Puesto;
import org.example.apprrhh.puesto.domain.PuestoRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class PuestoRepositoryAdapter implements PuestoRepository {
    private final PuestoJpaRepository puestoJpaRepository;

    @Override
    public Page<Puesto> findAll(Pageable pageable) {
        return puestoJpaRepository.findAll(pageable);
    }

    @Override
    public Optional<Puesto> findById(Long id) {
        return puestoJpaRepository.findById(id);
    }

    @Override
    public Puesto save(Puesto puesto) {
        return puestoJpaRepository.save(puesto);
    }

    @Override
    public void deleteById(Long id) {
        puestoJpaRepository.deleteById(id);
    }
}