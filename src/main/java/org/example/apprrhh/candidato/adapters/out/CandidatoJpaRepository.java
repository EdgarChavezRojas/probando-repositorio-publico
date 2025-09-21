package org.example.apprrhh.candidato.adapters.out;

import org.example.apprrhh.candidato.domain.Candidato;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CandidatoJpaRepository extends JpaRepository<Candidato, Long> {

    boolean existsByEmail(String email);
}
