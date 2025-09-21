package org.example.apprrhh.historialAntiguedadEmp.domain;

import org.example.apprrhh.historialAntiguedadEmp.application.dto.ResumenAntiguedadDTO;
import org.example.apprrhh.historialAntiguedadEmp.domain.HistorialAntiguedadEmp;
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

    Page<HistorialAntiguedadEmp> findByEmpleado_IdEmpleado(Long idEmpleado, Pageable pageable);

    Page<HistorialAntiguedadEmp> findByPeriodo(String periodo, Pageable pageable);

    Page<HistorialAntiguedadEmp> findByEmpleado_IdEmpleadoAndPeriodo(Long idEmpleado, String periodo, Pageable pageable);
    Optional<ResumenAntiguedadDTO> obtenerResumenPorEmpleado(Long idEmpleado);
    boolean existsByEmpleado_IdEmpleadoAndPeriodo(Long idEmpleado, String periodo);
    List<BigDecimal> findUltimoPorcentajeByEmpleado(Long idEmpleado);
}