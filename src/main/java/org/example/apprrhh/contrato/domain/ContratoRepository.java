package org.example.apprrhh.contrato.domain;


import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;

import java.util.Optional;

public interface ContratoRepository {
    Contrato save(Contrato contrato);
    Optional<Contrato> findById(Long id);
    Page<Contrato> findAll(Pageable pageable);
    void deleteById(Long id);

    // Queries de negocio
    Page<Contrato> findByEmpleadoNombre(String nombre, Pageable pageable);
    Page<Contrato> findByEmpleadoId(Long empleadoId, Pageable pageable);
    Page<Contrato> findByEstado(EstadoContrato estado, Pageable pageable);
    Page<Contrato> findPorVencerHasta(LocalDate limite, Pageable pageable);
    boolean existsById(Long idContrato);
}