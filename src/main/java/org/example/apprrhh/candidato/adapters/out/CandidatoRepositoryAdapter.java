package org.example.apprrhh.candidato.adapters.out;

import lombok.RequiredArgsConstructor;
import org.example.apprrhh.candidato.domain.Candidato;
import org.example.apprrhh.candidato.domain.CandidatoRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class CandidatoRepositoryAdapter implements CandidatoRepository {
    private final CandidatoJpaRepository candidatoJpaRepository;

    @Override
    public Page<Candidato> findAll(Pageable pageable) {
        return candidatoJpaRepository.findAll(pageable);
    }

    @Override
    public Optional<Candidato> findById(Long id) {
        return candidatoJpaRepository.findById(id);
    }

    @Override
    public Candidato save(Candidato candidato) {
        return candidatoJpaRepository.save(candidato);
    }

    @Override
    public void deleteById(Long id) {
        candidatoJpaRepository.deleteById(id);
    }

    @Override
    public boolean existsByEmail(String email) {
        return candidatoJpaRepository.existsByEmail(email);
    }
}