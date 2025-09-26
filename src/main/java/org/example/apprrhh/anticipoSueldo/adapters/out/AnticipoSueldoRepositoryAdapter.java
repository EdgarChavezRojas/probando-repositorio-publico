package org.example.apprrhh.anticipoSueldo.adapters.out;

import lombok.RequiredArgsConstructor;
import org.example.apprrhh.anticipoSueldo.application.dto.AnticipoSueldoReporteDTO;
import org.example.apprrhh.anticipoSueldo.application.dto.AnticipoSueldoReporteMensualView;
import org.example.apprrhh.anticipoSueldo.domain.AnticipoSueldo;
import org.example.apprrhh.anticipoSueldo.domain.AnticipoSueldoRepository;
import org.example.apprrhh.anticipoSueldo.domain.EstadoAnticipo;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@RequiredArgsConstructor
@Component
public class AnticipoSueldoRepositoryAdapter implements AnticipoSueldoRepository {

    private final AnticipoSueldoJpaRepository jpaRepository;

    @Override
    public AnticipoSueldo save(AnticipoSueldo anticipo) {
        return jpaRepository.save(anticipo);
    }

    @Override
    public Optional<AnticipoSueldo> findById(Long id) {
        return jpaRepository.findById(id);
    }

    @Override
    public void deleteById(Long id) {
        jpaRepository.deleteById(id);
    }

    @Override
    public Page<AnticipoSueldo> findAll(Pageable pageable) {
        return jpaRepository.findAll(pageable);
    }

    @Override
    public Page<AnticipoSueldo> findByEmpleado(Long idEmpleado, Pageable pageable) {
        return jpaRepository.findByEmpleado_IdEmpleado(idEmpleado, pageable);
    }

    @Override
    public Page<AnticipoSueldo> findByEstado(EstadoAnticipo estado, Pageable pageable) {
        return jpaRepository.findByEstadoAprobacion(estado, pageable);
    }

    @Override
    public Page<AnticipoSueldo> findByRangoFechas(LocalDate desde, LocalDate hasta, Pageable pageable) {
        return jpaRepository.findByRangoFechas(desde, hasta, pageable);
    }

    @Override
    public List<AnticipoSueldoReporteDTO> obtenerConsolidadoPorEstado() {
        return jpaRepository.obtenerConsolidadoPorEstado();
    }

    @Override
    public List<AnticipoSueldoReporteMensualView> obtenerConsolidadoMensual() {
        return jpaRepository.obtenerConsolidadoMensual();
    }

    @Override
    public boolean existsByEmpleado_IdEmpleadoAndEstadoAprobacionIn(Long idEmpleado, List<EstadoAnticipo> estados) {
        return jpaRepository.existsByEmpleado_IdEmpleadoAndEstadoAprobacionIn(idEmpleado, estados);
    }

    @Override
    public Long countByEmpleado_IdEmpleadoAndFechaSolicitudBetween(Long idEmpleado, LocalDate inicio, LocalDate fin) {
        return jpaRepository.countByEmpleado_IdEmpleadoAndFechaSolicitudBetween(idEmpleado, inicio, fin);
    }

    @Override
    public Optional<BigDecimal> sumMontoByEmpleadoAndPeriodo(Long idEmpleado, LocalDate inicio, LocalDate fin) {
        return jpaRepository.sumMontoByEmpleadoAndPeriodo(idEmpleado, inicio, fin);
    }
}