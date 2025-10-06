package org.example.apprrhh.okr.application;

import lombok.RequiredArgsConstructor;
import org.example.apprrhh.evaluacionDesempeno.domain.EvaluacionDesempeno;
import org.example.apprrhh.evaluacionDesempeno.domain.EvaluacionDesempenoRepository;
import org.example.apprrhh.okr.application.dto.*;
import org.example.apprrhh.okr.application.mapper.OKRMapper;
import org.example.apprrhh.okr.domain.OKR;
import org.example.apprrhh.okr.domain.OKRRepository;
import org.example.apprrhh.okr.infrastructure.OkrException;
import org.example.apprrhh.shared.infrastructure.ValidationUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class OKRService {

    private final OKRRepository repository;
    private final EvaluacionDesempenoRepository evaluacionRepo;
    private final OKRMapper mapper;



    @Transactional
    public OKRDTO crear(OKRRequest request) {
        validarRequest(request, true);
        String kpi = String.valueOf(calcularKpi(request));
        EvaluacionDesempeno eval = evaluacionRepo.findById(request.idEvaluacion())
                .orElseThrow(() -> new OkrException("La evaluación no existe: " + request.idEvaluacion()));

        if (repository.existsByEvaluacionAndKpi(request.idEvaluacion(), kpi)) {
            throw new OkrException("El KPI ya existe para esta evaluación: " + kpi);
        }

        OKR entity = mapper.toEntity(request);
        entity.setEvaluacion(eval);
        entity.setKpi(kpi);
        return mapper.toDTO(repository.save(entity));
    }

    @Transactional(readOnly = true)
    public OKRDTO obtener(Long idOkr) {
        return mapper.toDTO(
                repository.findById(idOkr).orElseThrow(() -> new OkrException("OKR no encontrado: " + idOkr))
        );
    }

    @Transactional(readOnly = true)
    public Page<OKRDTO> listarPorEvaluacion(Long idEvaluacion, Pageable pageable) {
        return repository.findByEvaluacion(idEvaluacion, pageable).map(mapper::toDTO);
    }

    @Transactional
    public OKRDTO actualizar(Long idOkr, OKRRequest request) {
            validarRequest(request, false);

            OKR existente = repository.findById(idOkr)
                .orElseThrow(() -> new OkrException("OKR no encontrado: " + idOkr));

            if (request.idEvaluacion() != null && !request.idEvaluacion().equals(existente.getEvaluacion().getIdEvaluacion())) {

            EvaluacionDesempeno nuevaEval = evaluacionRepo.findById(request.idEvaluacion())
                    .orElseThrow(() -> new OkrException("La evaluación no existe: " + request.idEvaluacion()));
            String kpi = String.valueOf(calcularKpi(request));
            existente.setKpi(kpi);
            if (repository.existsByEvaluacionAndKpi(request.idEvaluacion(), kpi)) {
                throw new OkrException("El KPI ya existe para la evaluación destino");
            }
            existente.setEvaluacion(nuevaEval);
            }

            mapper.updateFromDto(request, existente);
            return mapper.toDTO(repository.save(existente));
    }

    @Transactional
    public void eliminar(Long idOkr) {
        if (repository.findById(idOkr).isEmpty()) {
            throw new OkrException("OKR no encontrado: " + idOkr);
        }
        repository.deleteById(idOkr);
    }



    @Transactional(readOnly = true)
    public OKRCumplimientoDTO cumplimientoPromedioPorEvaluacion(Long idEvaluacion) {
        return repository.cumplimientoPromedioPorEvaluacion(idEvaluacion);
    }

    @Transactional(readOnly = true)
    public Page<OKRRankingDTO> rankingPorPeriodo(String periodo, Pageable pageable) {

        return repository.rankingPorPeriodo(periodo, pageable);
    }

    @Transactional(readOnly = true)
    public Page<OKRDTO> findAll(Pageable pageable) {
        return repository.findAll(pageable).map(mapper::toDTO);
    }

    @Transactional(readOnly = true)
    public Page<OKRDashboardResumenDTO> resumenDashboard(String desde, String hasta, Pageable pageable) {
        ValidationUtils.notBlank(desde, "Periodo 'desde' es obligatorio");
        ValidationUtils.notBlank(hasta, "Periodo 'hasta' es obligatorio");
        return repository.resumenDashboardEntrePeriodos(desde, hasta, pageable);
    }



    private void validarRequest(OKRRequest r, boolean crear) {
        try {
            ValidationUtils.notBlank(r.objetivo(), "Objetivo es obligatorio");
            if (crear) {
                ValidationUtils.notNull(r.idEvaluacion(), "idEvaluacion es obligatorio");
            }
            if (r.meta() == null || r.meta() <= 0) {
                throw new OkrException("La meta debe ser > 0");
            }
            if (r.resultado() != null && r.resultado() < 0) {
                throw new OkrException("El resultado no puede ser negativo");
            }
        } catch (IllegalArgumentException e) {
            throw new OkrException(e.getMessage());
        }
    }
    private double calcularKpi(OKRRequest okr) {
        if (okr.meta() == null || okr.meta() == 0 || okr.resultado() == null) return 0;
        return (okr.resultado() / okr.meta()) * 100;
    }
}