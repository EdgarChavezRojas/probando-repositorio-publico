package org.example.apprrhh.saldoVacaciones.domain;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;

public interface SaldoVacacionesRepository {
    SaldoVacaciones save(SaldoVacaciones entity);

    Optional<SaldoVacaciones> findById(Long id);

    void deleteById(Long id);

    Page<SaldoVacaciones> findAll(Pageable pageable);

    Page<SaldoVacaciones> findByEmpleado(Long idEmpleado, Pageable pageable);

    Optional<SaldoVacaciones> findByEmpleadoAndAnio(Long idEmpleado, Integer anio);
}
