package org.example.apprrhh.politicaVacaciones.adapters.out;

import org.example.apprrhh.politicaVacaciones.domain.PoliticaVacaciones;
import org.springframework.data.jpa.repository.JpaRepository;


public interface PoliticaVacacionesJpaRepository extends JpaRepository<PoliticaVacaciones, Long> {
    boolean existsByNombreIgnoreCase(String nombre);
}
