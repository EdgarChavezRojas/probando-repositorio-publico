package org.example.apprrhh.liquidacionAsistenciaDetalle.adapters.out;

import lombok.RequiredArgsConstructor;

import org.example.apprrhh.liquidacionAsistenciaDetalle.application.dto.ConsolidadoEmpleadoDTO;
import org.example.apprrhh.liquidacionAsistenciaDetalle.domain.LiquidacionAsistenciaDetalle;
import org.example.apprrhh.liquidacionAsistenciaDetalle.domain.LiquidacionAsistenciaDetalleRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class LiquidacionAsistenciaDetalleRepositoryAdapter implements LiquidacionAsistenciaDetalleRepository {

    private final LiquidacionAsistenciaDetalleJpaRepository jpa;

    @Override
    public LiquidacionAsistenciaDetalle save(LiquidacionAsistenciaDetalle entity) {
        return jpa.save(entity);
    }

    @Override
    public Optional<LiquidacionAsistenciaDetalle> findById(Long id) {
        return jpa.findById(id);
    }

    @Override
    public void deleteById(Long id) {
        jpa.deleteById(id);
    }

    @Override
    public Page<LiquidacionAsistenciaDetalle> findAll(Pageable pageable) {
        return jpa.findAll(pageable);
    }

    @Override
    public Page<LiquidacionAsistenciaDetalle> findByEmpleadoId(Long idEmpleado, Pageable pageable) {
        return jpa.findByEmpleado_IdEmpleado(idEmpleado, pageable);
    }

    @Override
    public ConsolidadoEmpleadoDTO obtenerConsolidadoPorEmpleado(Long idEmpleado) {
        return jpa.obtenerConsolidadoPorEmpleado(idEmpleado);
    }

    @Override
    public boolean existsById(Long id) {
        return jpa.existsById(id);
    }

    @Override
    public Page<ConsolidadoEmpleadoDTO> obtenerConsolidadoPorLiquidacion(Long idLiquidacionAsistencia, Pageable pageable) {
        return jpa.obtenerConsolidadoPorLiquidacion(idLiquidacionAsistencia, pageable);
    }

    @Override
    public Page<LiquidacionAsistenciaDetalle> findByLiquidacionId(Long idLiq, Pageable pageable) {
        return jpa.findByLiquidacionAsistencia_IdLiquidacionAsistencia(idLiq, pageable);
    }

    @Override
    public Optional<LiquidacionAsistenciaDetalle> findByLiquidacionIdAndEmpleadoId(Long idLiq, Long idEmpleado) {
        return jpa.findByLiquidacionAsistencia_IdLiquidacionAsistenciaAndEmpleado_IdEmpleado(idLiq, idEmpleado);
    }
}
