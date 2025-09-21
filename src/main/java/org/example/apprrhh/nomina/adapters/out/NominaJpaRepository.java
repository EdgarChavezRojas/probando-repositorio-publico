package org.example.apprrhh.nomina.adapters.out;

import org.example.apprrhh.nomina.domain.Nomina;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface NominaJpaRepository extends JpaRepository<Nomina,Long> {
    List<Nomina> findByPeriodoContainingIgnoreCase(String periodo);
    boolean existsByGrupoPlanilla_IdGrupoPlanillaAndPeriodo(Long idGrupoPlanilla, String periodo);
}
