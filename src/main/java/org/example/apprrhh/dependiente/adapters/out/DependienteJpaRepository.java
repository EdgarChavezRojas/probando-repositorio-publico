package org.example.apprrhh.dependiente.adapters.out;

import org.example.apprrhh.dependiente.domain.Dependiente;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DependienteJpaRepository extends JpaRepository<Dependiente,Long> {
    Page<Dependiente> findByEmpleado_IdEmpleado(Long idEmpleado, Pageable pageable);
    Page<Dependiente> findByEsBeneficiarioTrue(Pageable pageable);
}
