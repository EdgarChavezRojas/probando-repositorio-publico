package org.example.apprrhh.movVacacional.adapters.out;

import org.example.apprrhh.movVacacional.domain.MovVacacional;
import org.example.apprrhh.movVacacional.domain.OrigenMovimiento;
import org.example.apprrhh.movVacacional.domain.TipoMovimiento;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface MovVacacionalJpaRepository extends JpaRepository<MovVacacional, Long> {
    List<MovVacacional> findByEmpleado_IdEmpleado(Long idEmpleado);
    Page<MovVacacional> findByEmpleado_IdEmpleado(Long idEmpleado, Pageable pageable);
    Page<MovVacacional> findByFechaBetween(LocalDate desde, LocalDate hasta, Pageable pageable);

    Page<MovVacacional> findByTipo(TipoMovimiento tipo, Pageable pageable);

    Page<MovVacacional> findByOrigen(OrigenMovimiento origen, Pageable pageable);
}
