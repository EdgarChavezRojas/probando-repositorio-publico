package org.example.apprrhh.movVacacional.adapters.out;

import lombok.RequiredArgsConstructor;
import org.example.apprrhh.movVacacional.domain.MovVacacional;
import org.example.apprrhh.movVacacional.domain.MovVacacionalRepository;
import org.example.apprrhh.movVacacional.domain.OrigenMovimiento;
import org.example.apprrhh.movVacacional.domain.TipoMovimiento;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class MovVacacionalRepositoryAdapter implements MovVacacionalRepository {

    private final MovVacacionalJpaRepository jpa;

    @Override
    public MovVacacional save(MovVacacional entity) { return jpa.save(entity); }

    @Override
    public Optional<MovVacacional> findById(Long id) { return jpa.findById(id); }

    @Override
    public void deleteById(Long id) { jpa.deleteById(id); }

    @Override
    public Page<MovVacacional> findAll(Pageable pageable) { return jpa.findAll(pageable); }

    @Override
    public Page<MovVacacional> findByEmpleado(Long idEmpleado, Pageable pageable) {
        return new PageImpl<>(jpa.findByEmpleado_IdEmpleado(idEmpleado), pageable, pageable.getPageSize());
    }

    @Override
    public Page<MovVacacional> findByFechaBetween(LocalDate desde, LocalDate hasta, Pageable pageable) {
        return jpa.findByFechaBetween(desde, hasta, pageable);
    }

    @Override
    public Page<MovVacacional> findByTipo(String tipo,Pageable pageable) {
        return jpa.findByTipo(Enum.valueOf(TipoMovimiento.class, tipo.toUpperCase()), pageable);
    }

    @Override
    public Page<MovVacacional> findByOrigen(String origen, Pageable pageable) {
        return jpa.findByOrigen(Enum.valueOf(OrigenMovimiento.class, origen.toUpperCase()), pageable);
    }
}