package org.example.apprrhh.politicaVacaciones.adapters.out;

import lombok.RequiredArgsConstructor;
import org.example.apprrhh.politicaVacaciones.domain.PoliticaVacaciones;
import org.example.apprrhh.politicaVacaciones.domain.PoliticaVacacionesRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class PoliticaVacacionesAdapterRepository implements PoliticaVacacionesRepository {
    private final PoliticaVacacionesJpaRepository politicaJpaRepository;

    @Override
    public Page<PoliticaVacaciones> findAll(Pageable pageable) {
        return politicaJpaRepository.findAll(pageable);
    }

    @Override
    public Optional<PoliticaVacaciones> findById(Long id) {
        return politicaJpaRepository.findById(id);
    }

    @Override
    public PoliticaVacaciones save(PoliticaVacaciones politica) {
        return politicaJpaRepository.save(politica);
    }

    @Override
    public void deleteById(Long id) {
        politicaJpaRepository.deleteById(id);
    }

    @Override
    public boolean existsByNombreIgnoreCase(String nombre) {
        return politicaJpaRepository.existsByNombreIgnoreCase(nombre);
    }
}
