package org.example.apprrhh.tipoDependiente.adapters.out;

import org.example.apprrhh.tipoDependiente.domain.TipoDependiente;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface TipoDependienteJpaRepository extends JpaRepository<TipoDependiente,Long> {
    Optional<TipoDependiente> findByNombre(String nombre);
}
