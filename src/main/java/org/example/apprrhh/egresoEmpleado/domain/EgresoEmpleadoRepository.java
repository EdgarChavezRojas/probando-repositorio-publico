package org.example.apprrhh.egresoEmpleado.domain;

import org.example.apprrhh.egresoEmpleado.application.dto.ConsolidadoEgresoDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

public interface EgresoEmpleadoRepository {
    EgresoEmpleado save(EgresoEmpleado entity);
    Optional<EgresoEmpleado> findById(Long id);
    void deleteById(Long id);
    Page<EgresoEmpleado> findAll(Pageable pageable);

    // filtros avanzados
    Page<EgresoEmpleado> findByEmpleado_IdEmpleado(Long idEmpleado, Pageable pageable);
    Page<EgresoEmpleado> findByPeriodo(String periodo, Pageable pageable);
    Page<EgresoEmpleado> findByEstado(String estado, Pageable pageable);
    List<ConsolidadoEgresoDTO> obtenerConsolidadoPorPeriodo(String periodo);
    boolean existsByEmpleadoAndTipoAndPeriodo(Long idEmpleado, Long idTipoEgreso, String periodo);
}
