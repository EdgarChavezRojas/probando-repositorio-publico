package org.example.apprrhh.saldoVacaciones.adapters.out;

import org.example.apprrhh.saldoVacaciones.domain.SaldoVacaciones;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface SaldoVacacionesJpaRepository extends JpaRepository<SaldoVacaciones, Long> {
    Page<SaldoVacaciones> findByEmpleado_IdEmpleado(Long idEmpleado, Pageable pageable);
    Optional<SaldoVacaciones> findByEmpleado_IdEmpleadoAndAnio(Long idEmpleado, Integer anio);
}
