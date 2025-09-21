package org.example.apprrhh.pagoPersonal.domain;

import org.example.apprrhh.pagoPersonal.application.dto.ConsolidadoPagoEmpleadoDTO;
import org.example.apprrhh.pagoPersonal.application.dto.ConsolidadoPagoNominaDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface PagoPersonalRepository {
    PagoPersonal save(PagoPersonal entity);
    Optional<PagoPersonal> findById(Long id);
    void deleteById(Long id);
    Page<PagoPersonal> findAll(Pageable pageable);
    Page<PagoPersonal> findByEmpleado(Long idEmpleado, Pageable pageable);
    Page<PagoPersonal> findByEstado(EstadoPago estado, Pageable pageable);
    Page<PagoPersonal> findByFechaPagoBetween(LocalDateTime desde, LocalDateTime hasta, Pageable pageable);
    List<ConsolidadoPagoEmpleadoDTO> consolidadoPorEmpleado(LocalDateTime desde,
                                                             LocalDateTime hasta);
    List<ConsolidadoPagoNominaDTO> consolidadoPorNomina( LocalDateTime desde,
                                                         LocalDateTime hasta);
}
