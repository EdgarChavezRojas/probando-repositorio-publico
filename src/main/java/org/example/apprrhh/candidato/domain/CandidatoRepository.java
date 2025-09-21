package org.example.apprrhh.candidato.domain;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

public interface CandidatoRepository {
    Page<Candidato> findAll(Pageable pageable);
    Optional<Candidato> findById(Long id);
    Candidato save(Candidato candidato);
    void deleteById(Long id);
    boolean existsByEmail(String email);
}
