package org.example.apprrhh.cv.adapters.out;

import org.example.apprrhh.cv.domain.Cv;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CvJpaRepository extends JpaRepository<Cv, Long> {
    List<Cv> findByCandidato_IdCandidato(Long idCandidato);
    Optional<Cv> findByCandidato_IdCandidatoAndActivoTrue(Long idCandidato);
    boolean existsByCandidato_IdCandidatoAndHashSha256(Long idCandidato, String hashSha256);
}
