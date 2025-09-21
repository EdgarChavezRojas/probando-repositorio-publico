package org.example.apprrhh.okr.domain;

import org.example.apprrhh.okr.application.dto.OKRCumplimientoDTO;
import org.example.apprrhh.okr.application.dto.OKRDashboardResumenDTO;
import org.example.apprrhh.okr.application.dto.OKRRankingDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;

public interface OKRRepository {
    OKR save(OKR entity);
    Optional<OKR> findById(Long idOkr);
    void deleteById(Long idOkr);

    Page<OKR> findByEvaluacion(Long idEvaluacion, Pageable pageable);
    boolean existsByEvaluacionAndKpi(Long idEvaluacion, String kpi);

    Page<OKR> findAll(Pageable pageable);
    OKRCumplimientoDTO cumplimientoPromedioPorEvaluacion(Long idEvaluacion);
    Page<OKRRankingDTO> rankingPorPeriodo(String periodo, Pageable pageable);
    Page<OKRDashboardResumenDTO> resumenDashboardEntrePeriodos(String desde, String hasta, Pageable pageable);
}
