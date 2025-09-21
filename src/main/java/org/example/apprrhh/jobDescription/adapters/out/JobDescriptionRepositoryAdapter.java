package org.example.apprrhh.jobDescription.adapters.out;

import lombok.RequiredArgsConstructor;
import org.example.apprrhh.jobDescription.domain.JobDescription;
import org.example.apprrhh.jobDescription.domain.JobDescriptionRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class JobDescriptionRepositoryAdapter implements JobDescriptionRepository {

    private final JobDescriptionJpaRepository jpaRepository;

    @Override
    public JobDescription save(JobDescription jd) {
        return jpaRepository.save(jd);
    }

    @Override
    public Optional<JobDescription> findById(Long id) {
        return jpaRepository.findById(id);
    }

    @Override
    public List<JobDescription> findByVacanteId(Long idVacante) {
        return jpaRepository.findByVacante_IdVacante(idVacante);
    }




    @Override
    public Page<JobDescription> findAll(Pageable pageable) {
        return jpaRepository.findAll(pageable);
    }

    @Override
    public void deleteById(Long id) {
        jpaRepository.deleteById(id);
    }

    @Override
    public Page<JobDescription> findByFechaBetween(LocalDate desde, LocalDate hasta, Pageable pageable) {
        return jpaRepository.findByFechaBetween(desde, hasta, pageable);
    }

    @Override
    public boolean existsById(Long id) {
        return jpaRepository.existsById(id);
    }
}