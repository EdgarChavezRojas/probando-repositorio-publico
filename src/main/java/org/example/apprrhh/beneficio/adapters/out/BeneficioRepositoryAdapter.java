package org.example.apprrhh.beneficio.adapters.out;


import lombok.RequiredArgsConstructor;
import org.example.apprrhh.beneficio.domain.Beneficio;
import org.example.apprrhh.beneficio.domain.BeneficioRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class BeneficioRepositoryAdapter implements BeneficioRepository {
    private final BeneficioJpaRepository beneficioJpaRepository;



    @Override
    public Page<Beneficio> findAll(Pageable pageable) {
        return beneficioJpaRepository.findAll(pageable);
    }

    @Override
    public Optional<Beneficio> findById(Long id) {
        return beneficioJpaRepository.findById(id);
    }

    @Override
    public Beneficio save(Beneficio beneficio) {
        return beneficioJpaRepository.save(beneficio);
    }

    @Override
    public void deleteById(Long id) {
        beneficioJpaRepository.deleteById(id);
    }

    @Override
    public boolean existsByNombreIgnoreCase(String nombre) {
        return beneficioJpaRepository.existsByNombreIgnoreCase(nombre);
    }

    @Override
    public Page<Beneficio> searchByNombre(String nombre, Pageable pageable) {
        return beneficioJpaRepository.findByNombreContainingIgnoreCase(nombre, pageable);
    }

    @Override
    public Page<Beneficio> searchByTipo(String tipo, Pageable pageable) {
        return beneficioJpaRepository.findByTipoIgnoreCase(tipo, pageable);
    }
}
