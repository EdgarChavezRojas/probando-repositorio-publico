package org.example.apprrhh.jobDescription.domain;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface JobDescriptionRepository {
    JobDescription save(JobDescription jd);
    Optional<JobDescription> findById(Long id);
    List<JobDescription> findByVacanteId(Long idVacante);

    Page<JobDescription> findAll(Pageable pageable);
    void deleteById(Long id);
    Page<JobDescription> findByFechaBetween(LocalDate desde, LocalDate hasta, Pageable pageable);
    boolean existsById(Long id);
}
