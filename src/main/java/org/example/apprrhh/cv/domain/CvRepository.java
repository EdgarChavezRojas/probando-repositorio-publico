package org.example.apprrhh.cv.domain;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

public interface CvRepository {
    Cv save(Cv cv);
    Optional<Cv> findById(Long id);
    void deleteById(Long id);

    Page<Cv> findAll(Pageable pageable);

    List<Cv> findByCandidatoId(Long idCandidato);
    Optional<Cv> findActivoByCandidatoId(Long idCandidato);
    boolean existsByCandidatoIdAndHashSha256(Long idCandidato, String hash);
    boolean existsById(Long id);
}
