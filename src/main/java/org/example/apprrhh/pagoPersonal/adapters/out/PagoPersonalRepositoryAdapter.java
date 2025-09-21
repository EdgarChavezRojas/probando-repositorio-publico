package org.example.apprrhh.pagoPersonal.adapters.out;

import lombok.RequiredArgsConstructor;
import org.example.apprrhh.pagoPersonal.application.dto.ConsolidadoPagoEmpleadoDTO;
import org.example.apprrhh.pagoPersonal.application.dto.ConsolidadoPagoNominaDTO;
import org.example.apprrhh.pagoPersonal.domain.EstadoPago;
import org.example.apprrhh.pagoPersonal.domain.PagoPersonal;
import org.example.apprrhh.pagoPersonal.domain.PagoPersonalRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class PagoPersonalRepositoryAdapter implements PagoPersonalRepository {

    private final PagoPersonalJpaRepository pagoPersonalJpaRepository;
    @Override
    public PagoPersonal save(PagoPersonal entity) {
        return pagoPersonalJpaRepository.save(entity);
    }

    @Override
    public Optional<PagoPersonal> findById(Long id) {
        return pagoPersonalJpaRepository.findById(id);
    }

    @Override
    public void deleteById(Long id) {
        pagoPersonalJpaRepository.deleteById(id);
    }

    @Override
    public Page<PagoPersonal> findAll(Pageable pageable) {
        return pagoPersonalJpaRepository.findAll(pageable);
    }

    @Override
    public Page<PagoPersonal> findByEmpleado(Long idEmpleado, Pageable pageable) {
        return pagoPersonalJpaRepository.findByEmpleado_IdEmpleado(idEmpleado, pageable);
    }

    @Override
    public Page<PagoPersonal> findByEstado(EstadoPago estado, Pageable pageable) {
        return pagoPersonalJpaRepository.findByEstado(estado, pageable);
    }

    @Override
    public Page<PagoPersonal> findByFechaPagoBetween(LocalDateTime desde, LocalDateTime hasta, Pageable pageable) {
        return pagoPersonalJpaRepository.findByFechaPagoBetween(desde, hasta, pageable);
    }

    @Override
    public List<ConsolidadoPagoEmpleadoDTO> consolidadoPorEmpleado(LocalDateTime desde, LocalDateTime hasta) {
        return pagoPersonalJpaRepository.consolidadoPorEmpleado(desde, hasta);
    }

    @Override
    public List<ConsolidadoPagoNominaDTO> consolidadoPorNomina(LocalDateTime desde, LocalDateTime hasta) {
        return pagoPersonalJpaRepository.consolidadoPorNomina(hasta, desde);
    }
}
