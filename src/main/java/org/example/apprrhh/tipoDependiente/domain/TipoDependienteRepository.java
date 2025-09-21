package org.example.apprrhh.tipoDependiente.domain;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

public interface TipoDependienteRepository {
    TipoDependiente save(TipoDependiente tipo);
    Optional<TipoDependiente> findById(Long id);
    Optional<TipoDependiente> findByNombre(String nombre);
    Page<TipoDependiente> findAll(Pageable pageable);
    void deleteById(Long id);
}
