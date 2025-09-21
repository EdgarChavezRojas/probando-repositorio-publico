package org.example.apprrhh.liquidacionAsistenciaDetalle.domain;

import org.example.apprrhh.liquidacionAsistenciaDetalle.application.dto.ConsolidadoEmpleadoDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;


import java.util.List;
import java.util.Optional;

public interface LiquidacionAsistenciaDetalleRepository {
    LiquidacionAsistenciaDetalle save(LiquidacionAsistenciaDetalle entity);

    Optional<LiquidacionAsistenciaDetalle> findById(Long id);

    void deleteById(Long id);

    Page<LiquidacionAsistenciaDetalle> findAll(Pageable pageable);
    Page<LiquidacionAsistenciaDetalle> findByEmpleado_IdEmpleado(Long idEmpleado, Pageable pageable);
    ConsolidadoEmpleadoDTO obtenerConsolidadoPorEmpleado(Long idEmpleado);
    boolean existsById(Long id);
    Page<ConsolidadoEmpleadoDTO> obtenerConsolidadoPorLiquidacion(Long idLiquidacionAsistencia, Pageable pageable);
    Page<LiquidacionAsistenciaDetalle> findByLiquidacion_IdLiquidacionAsistencia(Long idLiq, Pageable pageable);
    Optional<LiquidacionAsistenciaDetalle> findByLiquidacion_IdLiquidacionAsistenciaAndEmpleado_IdEmpleado(Long idLiq, Long idEmpleado);
}
