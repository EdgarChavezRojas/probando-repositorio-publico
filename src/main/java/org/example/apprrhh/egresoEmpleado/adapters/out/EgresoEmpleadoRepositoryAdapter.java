package org.example.apprrhh.egresoEmpleado.adapters.out;

import lombok.RequiredArgsConstructor;
import org.example.apprrhh.egresoEmpleado.application.dto.ConsolidadoEgresoDTO;
import org.example.apprrhh.egresoEmpleado.domain.EgresoEmpleado;
import org.example.apprrhh.egresoEmpleado.domain.EgresoEmpleadoRepository;
import org.example.apprrhh.egresoEmpleado.domain.EstadoEgreso;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class EgresoEmpleadoRepositoryAdapter implements EgresoEmpleadoRepository {

    private final EgresoEmpleadoJpaRepository jpa;

    @Override
    public EgresoEmpleado save(EgresoEmpleado entity) {
        return jpa.save(entity);
    }

    @Override
    public Optional<EgresoEmpleado> findById(Long id) {
        return jpa.findById(id);
    }

    @Override
    public void deleteById(Long id) {
        jpa.deleteById(id);
    }

    @Override
    public Page<EgresoEmpleado> findAll(Pageable pageable) {
        return jpa.findAll(pageable);
    }

    @Override
    public Page<EgresoEmpleado> findByEmpleado_IdEmpleado(Long idEmpleado, Pageable pageable) {
        return jpa.findByEmpleado_IdEmpleado(idEmpleado, pageable);
    }

    @Override
    public Page<EgresoEmpleado> findByPeriodo(String periodo, Pageable pageable) {
        return jpa.findByPeriodo(periodo, pageable);
    }

    @Override
    public Page<EgresoEmpleado> findByEstado(String estado, Pageable pageable) {
        var enumEstado = EstadoEgreso.valueOf(estado.toUpperCase());
        return jpa.findByEstado(enumEstado, pageable);
    }

    @Override
    public List<ConsolidadoEgresoDTO> obtenerConsolidadoPorPeriodo(String periodo) {
        return jpa.obtenerConsolidadoPorPeriodo(periodo);
    }

    @Override
    public boolean existsByEmpleadoAndTipoAndPeriodo(Long idEmpleado, Long idTipoEgreso, String periodo) {
        return jpa.existsByEmpleado_IdEmpleadoAndTipoEgreso_IdTipoEgAndPeriodo(idEmpleado, idTipoEgreso, periodo);
    }
}