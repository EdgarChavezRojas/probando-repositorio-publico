package org.example.apprrhh.contrato.adapters.out;

import lombok.RequiredArgsConstructor;
import org.example.apprrhh.contrato.domain.Contrato;
import org.example.apprrhh.contrato.domain.ContratoRepository;
import org.example.apprrhh.contrato.domain.EstadoContrato;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;


import java.time.LocalDate;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class ContratoRepositoryAdapter implements ContratoRepository {
    private final ContratoJpaRepository jpa;
    @Override
    public Contrato save(Contrato contrato) {
        return jpa.save(contrato);
    }

    @Override
    public Optional<Contrato> findById(Long id) {
        return jpa.findById(id);
    }

    @Override
    public Page<Contrato> findAll(Pageable pageable) {
        return jpa.findAll(pageable);
    }

    @Override
    public void deleteById(Long id) {
        jpa.deleteById(id);
    }

    @Override
    public Page<Contrato> findByEmpleadoNombre(String nombre, Pageable pageable) {
        return jpa.findByEmpleadoDato(nombre, pageable);
    }

    @Override
    public Page<Contrato> findByEmpleadoId(Long empleadoId, Pageable pageable) {
        return jpa.findByEmpleado_IdEmpleado(empleadoId, pageable);
    }

    @Override
    public Page<Contrato> findByEstado(EstadoContrato estado, Pageable pageable) {
        return jpa.findByEstado(estado, pageable);
    }

    @Override
    public Page<Contrato> findPorVencerHasta(LocalDate limite, Pageable pageable) {
        return jpa.findPorVencerHasta(limite, pageable);
    }

    @Override
    public boolean existsById(Long idContrato) {
        return jpa.existsById(idContrato);
    }
}
