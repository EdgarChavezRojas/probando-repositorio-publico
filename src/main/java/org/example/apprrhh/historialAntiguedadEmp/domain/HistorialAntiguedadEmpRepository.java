package org.example.apprrhh.historialAntiguedadEmp.domain;

import org.example.apprrhh.historialAntiguedadEmp.application.dto.ResumenAntiguedadDTO;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface HistorialAntiguedadEmpRepository {

    HistorialAntiguedadEmp save(HistorialAntiguedadEmp entity);

    Optional<HistorialAntiguedadEmp> findById(Long id);

    boolean existsById(Long id);

    void deleteById(Long id);

    Page<HistorialAntiguedadEmp> findAll(Pageable pageable);

    Page<HistorialAntiguedadEmp> findByEmpleadoId(Long idEmpleado, Pageable pageable);
    Page<HistorialAntiguedadEmp> findByPeriodo(String periodo, Pageable pageable);
    Optional<ResumenAntiguedadDTO> obtenerResumenPorEmpleado(Long idEmpleado);
    boolean existsByEmpleadoIdAndPeriodo(Long idEmpleado, String periodo);
    List<BigDecimal> findUltimoPorcentajeByEmpleado(Long idEmpleado);
}