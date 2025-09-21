package org.example.apprrhh.permisoEspecial.adapters.out;

import org.example.apprrhh.permisoEspecial.domain.PermisoEspecial;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface PermisoEspecialJpaRepository extends JpaRepository<PermisoEspecial, Long> {
    Page<PermisoEspecial> findByEmpleado_IdEmpleado(Long idEmpleado, Pageable pageable);
    Page<PermisoEspecial> findByDesdeLessThanEqualAndHastaGreaterThanEqual(LocalDate desde, LocalDate hasta, Pageable pageable);
}
