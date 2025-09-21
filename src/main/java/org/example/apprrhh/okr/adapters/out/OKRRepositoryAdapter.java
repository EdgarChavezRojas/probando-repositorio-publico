package org.example.apprrhh.okr.adapters.out;

import lombok.RequiredArgsConstructor;
import org.example.apprrhh.okr.application.dto.OKRCumplimientoDTO;
import org.example.apprrhh.okr.application.dto.OKRDashboardResumenDTO;
import org.example.apprrhh.okr.application.dto.OKRRankingDTO;
import org.example.apprrhh.okr.domain.OKR;
import org.example.apprrhh.okr.domain.OKRRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class OKRRepositoryAdapter implements OKRRepository {

    private final OKRJpaRepository jpa;

    @Override public OKR save(OKR entity) { return jpa.save(entity); }
    @Override public Optional<OKR> findById(Long idOkr) { return jpa.findById(idOkr); }
    @Override public void deleteById(Long idOkr) { jpa.deleteById(idOkr); }

    @Override
    public Page<OKR> findByEvaluacion(Long idEvaluacion, Pageable pageable) {
        return jpa.findByEvaluacion_IdEvaluacion(idEvaluacion, pageable);
    }

    @Override
    public boolean existsByEvaluacionAndKpi(Long idEvaluacion, String kpi) {
        return jpa.existsByEvaluacion_IdEvaluacionAndKpiIgnoreCase(idEvaluacion, kpi);
    }

    @Override
    public Page<OKR> findAll(Pageable pageable) {
        return jpa.findAll(pageable);
    }

    @Override
    public OKRCumplimientoDTO cumplimientoPromedioPorEvaluacion(Long idEvaluacion) {
        return jpa.cumplimientoPromedioPorEvaluacion(idEvaluacion);
    }

    @Override
    public Page<OKRRankingDTO> rankingPorPeriodo(String periodo, Pageable pageable) {

        return jpa.rankingPorPeriodo(periodo, pageable);
    }

    @Override
    public Page<OKRDashboardResumenDTO> resumenDashboardEntrePeriodos(String desde, String hasta, Pageable pageable) {
        return jpa.resumenDashboardEntrePeriodos(desde, hasta, pageable);
    }
}