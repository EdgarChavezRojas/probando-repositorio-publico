package org.example.apprrhh.cv.adapters.out;

import lombok.RequiredArgsConstructor;
import org.example.apprrhh.cv.domain.Cv;
import org.example.apprrhh.cv.domain.CvRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class CvRepositoryAdapter implements CvRepository {

    private final CvJpaRepository jpaRepository;

    @Override
    public Cv save(Cv cv) {
        return jpaRepository.save(cv);
    }

    @Override
    public Optional<Cv> findById(Long id) {
        return jpaRepository.findById(id);
    }



    @Override
    public void deleteById(Long id) {
        jpaRepository.deleteById(id);
    }

    @Override
    public Page<Cv> findAll(Pageable pageable) {
        return jpaRepository.findAll(pageable);
    }

    @Override
    public List<Cv> findByCandidatoId(Long idCandidato) {
        return jpaRepository.findByCandidato_IdCandidato(idCandidato);
    }

    @Override
    public Optional<Cv> findActivoByCandidatoId(Long idCandidato) {
        return jpaRepository.findByCandidato_IdCandidatoAndActivoTrue(idCandidato);
    }

    @Override
    public boolean existsByCandidatoIdAndHashSha256(Long idCandidato, String hash) {
        return jpaRepository.existsByCandidato_IdCandidatoAndHashSha256(idCandidato, hash);
    }

    @Override
    public boolean existsById(Long id) {
        return jpaRepository.existsById(id);
    }
}
