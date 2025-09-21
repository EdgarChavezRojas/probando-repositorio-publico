package org.example.apprrhh.politicaVacaciones.domain;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

public interface PoliticaVacacionesRepository {
    Page<PoliticaVacaciones> findAll(Pageable pageable);
    Optional<PoliticaVacaciones> findById(Long id);
    PoliticaVacaciones save(PoliticaVacaciones politica);
    void deleteById(Long id);
    boolean existsByNombreIgnoreCase(String nombre);
}
