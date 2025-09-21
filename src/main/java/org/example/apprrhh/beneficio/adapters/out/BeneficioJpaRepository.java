package org.example.apprrhh.beneficio.adapters.out;

import org.example.apprrhh.beneficio.domain.Beneficio;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BeneficioJpaRepository extends JpaRepository<Beneficio, Long> {
    boolean existsByNombreIgnoreCase(String nombre);
    Page<Beneficio> findByNombreContainingIgnoreCase(String nombre, Pageable pageable);
    Page<Beneficio> findByTipoIgnoreCase(String tipo, Pageable pageable);
}
