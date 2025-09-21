package org.example.apprrhh.vacante.adapters.out;

import lombok.RequiredArgsConstructor;
import org.example.apprrhh.vacante.domain.EstadoVacante;
import org.example.apprrhh.vacante.domain.Vacante;
import org.example.apprrhh.vacante.domain.VacanteRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@RequiredArgsConstructor
@Component
public class VacanteRepositoryAdapter implements VacanteRepository {

    private final VacanteJpaRepository jpaRepository;

    @Override
    public Vacante save(Vacante vacante) {
        return jpaRepository.save(vacante);
    }

    @Override
    public Optional<Vacante> findById(Long id) {
        return jpaRepository.findById(id);
    }

    @Override
    public Page<Vacante> findAll(Pageable pageable) {
        return jpaRepository.findAll(pageable);
    }

    @Override
    public void deleteById(Long id) {
        jpaRepository.deleteById(id);
    }

    @Override
    public Page<Vacante> findByEstado(EstadoVacante estado, Pageable pageable) {
        return jpaRepository.findByEstado(estado, pageable);
    }

    @Override
    public Page<Vacante> findByTituloContainingIgnoreCase(String titulo, Pageable pageable) {
        return jpaRepository.findByTituloContainingIgnoreCase(titulo, pageable);
    }
}