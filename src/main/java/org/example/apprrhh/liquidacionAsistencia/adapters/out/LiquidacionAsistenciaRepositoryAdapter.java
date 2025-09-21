package org.example.apprrhh.liquidacionAsistencia.adapters.out;

import lombok.RequiredArgsConstructor;
import org.example.apprrhh.liquidacionAsistencia.domain.EstadoLiquidacion;
import org.example.apprrhh.liquidacionAsistencia.domain.LiquidacionAsistencia;
import org.example.apprrhh.liquidacionAsistencia.domain.LiquidacionAsistenciaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
@Component
@RequiredArgsConstructor
public class LiquidacionAsistenciaRepositoryAdapter implements LiquidacionAsistenciaRepository {
    private final LiquidacionAsistenciaJpaRepository jpaRepository;
    @Override
    public LiquidacionAsistencia save(LiquidacionAsistencia entity) {
        return jpaRepository.save(entity);
    }

    @Override
    public Optional<LiquidacionAsistencia> findById(Long id) {
        return jpaRepository.findById(id);
    }

    @Override
    public Page<LiquidacionAsistencia> findByEstado(EstadoLiquidacion estado, Pageable pageable) {
        return jpaRepository.findByEstado(estado, pageable);
    }

    @Override
    public Page<LiquidacionAsistencia> findByPeriodo(String periodo, Pageable pageable) {
        return jpaRepository.findByPeriodo(periodo, pageable);
    }

    @Override
    public Optional<LiquidacionAsistencia> findByNominaAndPeriodo(Long idNomina, String periodo) {
        return jpaRepository.findByNominaIdNominaAndPeriodo(idNomina, periodo);
    }

    @Override
    public void deleteById(Long id) {
        jpaRepository.deleteById(id);
    }

    @Override
    public Page<LiquidacionAsistencia> findByFechaProceso(LocalDate fecha, Pageable pageable) {
        return jpaRepository.findByFechaProceso(fecha, pageable);
    }

    @Override
    public boolean existsByNomina_IdNominaAndPeriodo(Long idNomina, String periodo) {
        return jpaRepository.existsByNomina_IdNominaAndPeriodo(idNomina, periodo);
    }

    @Override
    public Page<LiquidacionAsistencia> findAll(Pageable pageable) {
        return jpaRepository.findAll(pageable);
    }

    @Override
    public boolean existsById(Long id) {
        return jpaRepository.existsById(id);
    }
}
