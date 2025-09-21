package org.example.apprrhh.dependiente.adapters.out;

import lombok.RequiredArgsConstructor;
import org.example.apprrhh.dependiente.domain.Dependiente;
import org.example.apprrhh.dependiente.domain.DependienteRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class DependienteRepositoryAdapter implements DependienteRepository {

    private final DependienteJpaRepository jpaRepository;
    @Override
    public Dependiente save(Dependiente dependiente) {
        return jpaRepository.save(dependiente);
    }

    @Override
    public Optional<Dependiente> findById(Long id) {
        return jpaRepository.findById(id);
    }

    @Override
    public void deleteById(Long id) {
        jpaRepository.deleteById(id);
    }

    @Override
    public Page<Dependiente> findAll(Pageable pageable) {
        return jpaRepository.findAll(pageable);
    }

    @Override
    public Page<Dependiente> findByEmpleado(Long idEmpleado, Pageable pageable) {
        return jpaRepository.findByEmpleado_IdEmpleado(idEmpleado, pageable);
    }

    @Override
    public Page<Dependiente> findBeneficiarios(Pageable pageable) {
        return jpaRepository.findByEsBeneficiarioTrue(pageable);
    }
}
