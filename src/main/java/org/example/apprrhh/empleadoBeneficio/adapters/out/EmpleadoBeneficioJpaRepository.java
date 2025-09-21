package org.example.apprrhh.empleadoBeneficio.adapters.out;

import org.example.apprrhh.empleadoBeneficio.domain.EmpleadoBeneficio;
import org.example.apprrhh.empleadoBeneficio.domain.EmpleadoBeneficioId;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EmpleadoBeneficioJpaRepository extends JpaRepository<EmpleadoBeneficio, EmpleadoBeneficioId> {
}
