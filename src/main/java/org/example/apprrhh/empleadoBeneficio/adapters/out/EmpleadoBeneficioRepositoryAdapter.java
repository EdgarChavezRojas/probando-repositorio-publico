package org.example.apprrhh.empleadoBeneficio.adapters.out;

import lombok.RequiredArgsConstructor;
import org.example.apprrhh.boletaDeduccion.adapters.out.BoletaDeduccionJpaRepository;
import org.example.apprrhh.boletaDeduccion.domain.BoletaDeduccionRepository;
import org.example.apprrhh.empleadoBeneficio.domain.EmpleadoBeneficio;
import org.example.apprrhh.empleadoBeneficio.domain.EmpleadoBeneficioId;
import org.example.apprrhh.empleadoBeneficio.domain.EmpleadoBeneficioRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@RequiredArgsConstructor
@Component
public class EmpleadoBeneficioRepositoryAdapter implements EmpleadoBeneficioRepository {
    private final EmpleadoBeneficioJpaRepository jpaRepository;


    @Override
    public EmpleadoBeneficio save(EmpleadoBeneficio entity) {
        return jpaRepository.save(entity);
    }

    @Override
    public Optional<EmpleadoBeneficio> findById(EmpleadoBeneficioId id) {
        return jpaRepository.findById(id);
    }

    @Override
    public Page<EmpleadoBeneficio> findAll(Pageable pageable) {
        return jpaRepository.findAll(pageable);
    }

    @Override
    public void deleteById(EmpleadoBeneficioId id) {
        jpaRepository.deleteById(id);
    }
}
