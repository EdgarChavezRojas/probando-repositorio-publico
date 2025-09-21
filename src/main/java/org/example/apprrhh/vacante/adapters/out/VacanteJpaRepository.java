package org.example.apprrhh.vacante.adapters.out;

import org.example.apprrhh.departamento.domain.Departamento;
import org.example.apprrhh.vacante.domain.EstadoVacante;
import org.example.apprrhh.vacante.domain.Vacante;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface VacanteJpaRepository extends JpaRepository<Vacante, Long> {
    Page<Vacante> findByEstado(EstadoVacante estado, Pageable pageable);
    Page<Vacante> findByTituloContainingIgnoreCase(String titulo, Pageable pageable);
}
