package org.example.apprrhh.jobDescription.adapters.out;

import org.example.apprrhh.jobDescription.domain.JobDescription;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface JobDescriptionJpaRepository extends JpaRepository<JobDescription, Long> {
    List<JobDescription> findByVacante_IdVacante(Long idVacante);


    Page<JobDescription> findByFechaBetween(LocalDate desde, LocalDate hasta, Pageable pageable);
}
