package org.example.apprrhh.pagoPersonal.adapters.out;

import lombok.RequiredArgsConstructor;

import org.example.apprrhh.pagoPersonal.application.dto.ConsolidadoPagoEmpleadoView;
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
    public List<ConsolidadoPagoEmpleadoView> consolidadoPorEmpleado(LocalDateTime desde, LocalDateTime hasta) {
        return pagoPersonalJpaRepository.consolidadoPorEmpleadoEntreFechas(desde, hasta);
    }


    @Override
    public List<ConsolidadoPagoEmpleadoView> consolidadoPorEmpleadoDesde(LocalDateTime desde) {
        return pagoPersonalJpaRepository.consolidadoPorEmpleadoDesde(desde);
    }

    @Override
    public List<ConsolidadoPagoEmpleadoView> consolidadoPorEmpleadoHasta(LocalDateTime hasta) {
        return pagoPersonalJpaRepository.consolidadoPorEmpleadoHasta(hasta);
    }

    @Override
    public List<ConsolidadoPagoEmpleadoView> consolidadoPorEmpleadoTodos() {
        return pagoPersonalJpaRepository.consolidadoPorEmpleadoTodos();
    }

    @Override
    public List<ConsolidadoPagoNominaDTO> consolidadoPorNominaEntreFechas(LocalDateTime desde, LocalDateTime hasta) {
        return pagoPersonalJpaRepository.consolidadoPorNominaEntreFechas(desde, hasta);
    }

    @Override
    public List<ConsolidadoPagoNominaDTO> consolidadoPorNominaDesde(LocalDateTime desde) {
        return pagoPersonalJpaRepository.consolidadoPorNominaDesde(desde);
    }

    @Override
    public List<ConsolidadoPagoNominaDTO> consolidadoPorNominaHasta(LocalDateTime hasta) {
        return pagoPersonalJpaRepository.consolidadoPorNominaHasta(hasta);
    }

    @Override
    public List<ConsolidadoPagoNominaDTO> consolidadoPorNominaTodos() {
        return pagoPersonalJpaRepository.consolidadoPorNominaTodos();
    }
}
