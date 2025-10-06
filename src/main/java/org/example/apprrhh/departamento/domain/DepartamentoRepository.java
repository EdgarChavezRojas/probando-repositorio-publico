package org.example.apprrhh.departamento.domain;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

public interface DepartamentoRepository {
    Departamento save(Departamento departamento);
    Optional<Departamento> findById(Long id);
    Page<Departamento> findAll(Pageable pageable);
    void deleteById(Long id);
    boolean existsByNombre(String nombre);
    List<Departamento> findByNombre(String nombre);
    Page<Departamento> findByEstado(Boolean estado, Pageable pageable);
}
