package org.example.apprrhh.historialAntiguedadEmp.adapters.out;

import org.example.apprrhh.historialAntiguedadEmp.application.dto.ResumenAntiguedadDTO;
import org.example.apprrhh.historialAntiguedadEmp.domain.HistorialAntiguedadEmp;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface HistorialAntiguedadEmpJpaRepository extends JpaRepository<HistorialAntiguedadEmp, Long> {
    Page<HistorialAntiguedadEmp> findByEmpleado_IdEmpleado(Long idEmpleado, Pageable pageable);

    Page<HistorialAntiguedadEmp> findByPeriodo(String periodo, Pageable pageable);

    Page<HistorialAntiguedadEmp> findByEmpleado_IdEmpleadoAndPeriodo(Long idEmpleado, String periodo, Pageable pageable);

    boolean existsByEmpleado_IdEmpleadoAndPeriodo(Long idEmpleado, String periodo);
    @Query("""
           SELECT new org.example.apprrhh.historialAntiguedadEmp.application.dto.ResumenAntiguedadDTO(
               h.empleado.idEmpleado,
               COUNT(h),
               MAX(h.aniosCalc),
               AVG(h.porcentajeAplicado)
           )
           FROM HistorialAntiguedadEmp h
           WHERE h.empleado.idEmpleado = :idEmpleado
           GROUP BY h.empleado.idEmpleado
          """)
    Optional<ResumenAntiguedadDTO> obtenerResumenPorEmpleado(Long idEmpleado);

    @Query("""
           SELECT h.porcentajeAplicado
           FROM HistorialAntiguedadEmp h
           WHERE h.empleado.idEmpleado = :idEmpleado
           ORDER BY h.idHist DESC
           """)
    List<BigDecimal> findUltimoPorcentajeByEmpleado(Long idEmpleado);
}
