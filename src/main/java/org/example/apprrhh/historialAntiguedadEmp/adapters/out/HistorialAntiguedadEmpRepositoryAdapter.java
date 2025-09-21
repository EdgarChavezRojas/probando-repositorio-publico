package org.example.apprrhh.historialAntiguedadEmp.adapters.out;

import lombok.RequiredArgsConstructor;
import org.example.apprrhh.historialAntiguedadEmp.application.dto.ResumenAntiguedadDTO;
import org.example.apprrhh.historialAntiguedadEmp.domain.HistorialAntiguedadEmp;
import org.example.apprrhh.historialAntiguedadEmp.domain.HistorialAntiguedadEmpRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;


import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class HistorialAntiguedadEmpRepositoryAdapter implements HistorialAntiguedadEmpRepository {

    private final HistorialAntiguedadEmpJpaRepository jpa;

    @Override
    public HistorialAntiguedadEmp save(HistorialAntiguedadEmp entity) {
        return jpa.save(entity);
    }

    @Override
    public Optional<HistorialAntiguedadEmp> findById(Long id) {
        return jpa.findById(id);
    }

    @Override
    public boolean existsById(Long id) {
        return jpa.existsById(id);
    }

    @Override
    public void deleteById(Long id) {
        jpa.deleteById(id);
    }

    @Override
    public Page<HistorialAntiguedadEmp> findAll(Pageable pageable) {
        return jpa.findAll(pageable);
    }

    @Override
    public Page<HistorialAntiguedadEmp> findByEmpleado_IdEmpleado(Long idEmpleado, Pageable pageable) {
        return jpa.findByEmpleado_IdEmpleado(idEmpleado, pageable);
    }

    @Override
    public Page<HistorialAntiguedadEmp> findByPeriodo(String periodo, Pageable pageable) {
        return jpa.findByPeriodo(periodo, pageable);
    }

    @Override
    public Page<HistorialAntiguedadEmp> findByEmpleado_IdEmpleadoAndPeriodo(Long idEmpleado, String periodo, Pageable pageable) {
        return jpa.findByEmpleado_IdEmpleadoAndPeriodo(idEmpleado, periodo, pageable);
    }

    @Override
    public Optional<ResumenAntiguedadDTO> obtenerResumenPorEmpleado(Long idEmpleado) {
        return jpa.obtenerResumenPorEmpleado(idEmpleado);
    }

    @Override
    public boolean existsByEmpleado_IdEmpleadoAndPeriodo(Long idEmpleado, String periodo) {
        return jpa.existsByEmpleado_IdEmpleadoAndPeriodo(idEmpleado, periodo);
    }

    @Override
    public List<BigDecimal> findUltimoPorcentajeByEmpleado(Long idEmpleado) {
        return jpa.findUltimoPorcentajeByEmpleado(idEmpleado);
    }
}