package org.example.apprrhh.nomina.domain;

import java.util.List;
import java.util.Optional;

public interface NominaRepository {
    Nomina save(Nomina entity);

    Optional<Nomina> findById(Long id);

    void deleteById(Long id);

    boolean existsById(Long id);

    List<Nomina> findAll();

    List<Nomina> findByPeriodoContainingIgnoreCase(String periodoLike);

    boolean existsByGrupoPlanillaAndPeriodo(Long idGrupo, String periodo);
}
