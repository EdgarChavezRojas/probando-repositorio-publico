package org.example.apprrhh.nomina.adapters.out;


import lombok.RequiredArgsConstructor;
import org.example.apprrhh.nomina.domain.Nomina;
import org.example.apprrhh.nomina.domain.NominaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class NominaRepositoryAdapter implements NominaRepository {

    private final NominaJpaRepository jpa;

    @Override
    public Nomina save(Nomina entity) {
        return jpa.save(entity);
    }

    @Override
    public Optional<Nomina> findById(Long id) {
        return jpa.findById(id);
    }

    @Override
    public void deleteById(Long id) {
        jpa.deleteById(id);
    }

    @Override
    public boolean existsById(Long id) {
        return jpa.existsById(id);
    }

    @Override
    public List<Nomina> findAll() {
        return jpa.findAll();
    }

    @Override
    public List<Nomina> findByPeriodoContainingIgnoreCase(String periodoLike) {
        return jpa.findByPeriodoContainingIgnoreCase(periodoLike);
    }

    @Override
    public boolean existsByGrupoPlanillaAndPeriodo(Long idGrupo, String periodo) {
        return jpa.existsByGrupoPlanilla_IdGrupoPlanillaAndPeriodo(idGrupo, periodo);
    }
}