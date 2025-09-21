package org.example.apprrhh.dependiente.domain;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;

public interface DependienteRepository {
    Dependiente save(Dependiente dependiente);
    Optional<Dependiente> findById(Long id);
    void deleteById(Long id);
    Page<Dependiente> findAll(Pageable pageable);
    Page<Dependiente> findByEmpleado(Long idEmpleado, Pageable pageable);
    Page<Dependiente> findBeneficiarios(Pageable pageable);
}