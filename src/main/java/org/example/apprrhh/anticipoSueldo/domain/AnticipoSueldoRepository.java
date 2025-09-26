package org.example.apprrhh.anticipoSueldo.domain;

import org.example.apprrhh.anticipoSueldo.application.dto.AnticipoSueldoReporteDTO;
import org.example.apprrhh.anticipoSueldo.application.dto.AnticipoSueldoReporteMensualView;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface AnticipoSueldoRepository {

    AnticipoSueldo save(AnticipoSueldo entity);

    Optional<AnticipoSueldo> findById(Long id);

    void deleteById(Long id);

    Page<AnticipoSueldo> findAll(Pageable pageable);

    Page<AnticipoSueldo> findByEmpleado(Long idEmpleado, Pageable pageable);

    Page<AnticipoSueldo> findByEstado(EstadoAnticipo estado, Pageable pageable);

    Page<AnticipoSueldo> findByRangoFechas(LocalDate desde, LocalDate hasta, Pageable pageable);
    List<AnticipoSueldoReporteDTO> obtenerConsolidadoPorEstado();
    List<AnticipoSueldoReporteMensualView> obtenerConsolidadoMensual();

    boolean existsByEmpleado_IdEmpleadoAndEstadoAprobacionIn(Long idEmpleado, List<EstadoAnticipo> estados);

    Long countByEmpleado_IdEmpleadoAndFechaSolicitudBetween(Long idEmpleado, LocalDate inicio, LocalDate fin);
    Optional<BigDecimal> sumMontoByEmpleadoAndPeriodo(
           Long idEmpleado,
           LocalDate inicio,
           LocalDate fin
    );
}