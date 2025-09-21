package org.example.apprrhh.empleadoBeneficio.domain;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

public interface EmpleadoBeneficioRepository {
    EmpleadoBeneficio save(EmpleadoBeneficio entity);
    Optional<EmpleadoBeneficio> findById(EmpleadoBeneficioId id);
    Page<EmpleadoBeneficio> findAll(Pageable pageable);
    void deleteById(EmpleadoBeneficioId id);
}
