package org.example.apprrhh.saldoVacaciones.adapters.out;

import lombok.RequiredArgsConstructor;
import org.example.apprrhh.saldoVacaciones.domain.SaldoVacaciones;
import org.example.apprrhh.saldoVacaciones.domain.SaldoVacacionesRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.util.Optional;
@Component
@RequiredArgsConstructor
public class SaldoVacacionesRepositoryAdapter implements SaldoVacacionesRepository {
    private final SaldoVacacionesJpaRepository jpa;

    @Override
    public SaldoVacaciones save(SaldoVacaciones entity) {
        return jpa.save(entity);
    }

    @Override
    public Optional<SaldoVacaciones> findById(Long id) {
        return jpa.findById(id);
    }

    @Override
    public void deleteById(Long id) {
        jpa.deleteById(id);
    }

    @Override
    public Page<SaldoVacaciones> findAll(Pageable pageable) {
        return jpa.findAll(pageable);
    }

    @Override
    public Page<SaldoVacaciones> findByEmpleado(Long idEmpleado, Pageable pageable) {
        return jpa.findByEmpleado_IdEmpleado(idEmpleado, pageable);
    }

    @Override
    public Optional<SaldoVacaciones> findByEmpleadoAndAnio(Long idEmpleado, Integer anio) {
        return jpa.findByEmpleado_IdEmpleadoAndAnio(idEmpleado, anio);
    }
}
