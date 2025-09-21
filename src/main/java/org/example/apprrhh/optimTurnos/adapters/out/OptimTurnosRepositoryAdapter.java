package org.example.apprrhh.optimTurnos.adapters.out;

import lombok.RequiredArgsConstructor;
import org.example.apprrhh.optimTurnos.domain.OptimTurnos;
import org.example.apprrhh.optimTurnos.domain.OptimTurnosRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class OptimTurnosRepositoryAdapter implements OptimTurnosRepository {

    private final OptimTurnosJpaRepository jpa;

    @Override
    public OptimTurnos save(OptimTurnos entity) {
        return jpa.save(entity);
    }

    @Override
    public Optional<OptimTurnos> findById(Long id) {
        return jpa.findById(id);
    }

    @Override
    public void deleteById(Long id) {
        jpa.deleteById(id);
    }

    @Override
    public Page<OptimTurnos> findAll(Pageable pageable) {
        return jpa.findAll(pageable);
    }

    @Override
    public Page<OptimTurnos> findByPeriodo(String periodo, Pageable pageable) {
        return jpa.findByPeriodo(periodo, pageable);
    }

    @Override
    public Page<OptimTurnos> findByModelo(Long idModelo, Pageable pageable) {
        return jpa.findByModelo_IdModelo(idModelo, pageable);
    }

    @Override
    public Page<OptimTurnos> findRecientes(Pageable pageable) {
        return jpa.findRecientes(pageable);
    }

    @Override
    public boolean existsByPeriodoAndModelo(String periodo, Long idModelo) {
        return jpa.existsByPeriodoAndModelo_IdModelo(periodo, idModelo);
    }

    @Override
    public List<Object[]> obtenerResumenPorPeriodo() {
        return jpa.obtenerResumenPorPeriodo();
    }

    @Override
    public Page<OptimTurnos> findByPeriodoFechas(LocalDateTime desde, LocalDateTime hasta, Pageable pageable) {
        return jpa.findByPeriodoFechas(desde, hasta, pageable);
    }
}