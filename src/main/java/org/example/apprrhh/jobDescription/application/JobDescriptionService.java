package org.example.apprrhh.jobDescription.application;

import lombok.RequiredArgsConstructor;
import org.example.apprrhh.jdEmbedding.application.JobDescriptionEmbeddingService;
import org.example.apprrhh.jobDescription.application.dto.JobDescriptionDTO;
import org.example.apprrhh.jobDescription.application.dto.JobDescriptionRequest;
import org.example.apprrhh.jobDescription.application.mapper.JobDescriptionMapper;
import org.example.apprrhh.jobDescription.domain.JobDescription;
import org.example.apprrhh.jobDescription.domain.JobDescriptionRepository;
import org.example.apprrhh.jobDescription.infrastructure.JobDescriptionException;
import org.example.apprrhh.vacante.domain.VacanteRepository;import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.context.ApplicationEventPublisher;
import org.example.apprrhh.jobDescription.application.event.JobDescriptionCreadaEvent;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class JobDescriptionService {

    private final JobDescriptionRepository repository;
    private final VacanteRepository vacanteRepository;
    private final JobDescriptionMapper mapper;
    private final JobDescriptionEmbeddingService jdEmbeddingService;
    private final ApplicationEventPublisher eventPublisher;

    @Transactional(readOnly = true)
    public JobDescriptionDTO obtener(Long id) {
        return repository.findById(id)
                .map(mapper::toDTO)
                .orElseThrow(() -> new JobDescriptionException("JobDescription no encontrada"));
    }
    @Transactional(readOnly = true)
    public List<JobDescriptionDTO> listarPorVacante(Long idVacante) {
        return repository.findByVacanteId(idVacante)
                .stream().map(mapper::toDTO).toList();
    }

    public void eliminar(Long id) {
        if (!repository.existsById(id)) throw new JobDescriptionException("JobDescription no encontrada");
        repository.deleteById(id);
    }


    public JobDescriptionDTO crear(JobDescriptionRequest request, String modelo) {
        var vacante = vacanteRepository.findById(request.idVacante())
                .orElseThrow(() -> new JobDescriptionException("Vacante no encontrada"));
        JobDescription entity = mapper.toEntity(request);
        entity.setVacante(vacante);
        entity = repository.save(entity);
        eventPublisher.publishEvent(new JobDescriptionCreadaEvent(entity.getIdJobDescription(), modelo));
        return mapper.toDTO(entity);
    }

    public JobDescriptionDTO actualizar(Long id, JobDescriptionRequest request, String modelo) {
        var entity = repository.findById(id)
                .orElseThrow(() -> new JobDescriptionException("JobDescription no encontrada"));
        var vacante = vacanteRepository.findById(request.idVacante())
                .orElseThrow(() -> new JobDescriptionException("Vacante no encontrada"));
        entity.setVacante(vacante);
        entity.setTexto(request.texto());
        entity.setFecha(java.time.LocalDate.now());

        entity = repository.save(entity);
        eventPublisher.publishEvent(new JobDescriptionCreadaEvent(entity.getIdJobDescription(), modelo));
        return mapper.toDTO(entity);
    }
    @Transactional(readOnly = true)
    public Page<JobDescriptionDTO> listarPaginado(Pageable pageable) {
        return repository.findAll(pageable).map(mapper::toDTO);
    }
    @Transactional(readOnly = true)
    public Page<JobDescriptionDTO> buscarPorFechas(java.time.LocalDate desde, java.time.LocalDate hasta, Pageable pageable) {
        return repository.findByFechaBetween(desde, hasta, pageable).map(mapper::toDTO);
    }


}