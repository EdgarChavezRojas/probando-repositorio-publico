package org.example.apprrhh.vacante.adapters.out;


import org.example.apprrhh.vacante.domain.EstadoVacante;
import org.example.apprrhh.vacante.domain.Vacante;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VacanteJpaRepository extends JpaRepository<Vacante, Long> {
    Page<Vacante> findByEstado(EstadoVacante estado, Pageable pageable);
    Page<Vacante> findByTituloContainingIgnoreCase(String titulo, Pageable pageable);
}
