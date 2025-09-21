package org.example.apprrhh.evaluacionDesempeno.domain;

import org.example.apprrhh.evaluacionDesempeno.application.dto.ConsolidadoEvaluacionDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.*;

public interface EvaluacionDesempenoRepository {
    EvaluacionDesempeno save(EvaluacionDesempeno entity);
    Optional<EvaluacionDesempeno> findById(Long id);
    void deleteById(Long id);
    Page<EvaluacionDesempeno> findAll(Pageable pageable);
    Page<EvaluacionDesempeno> findByEmpleado(Long idEmpleado, Pageable pageable);
    Page<EvaluacionDesempeno> findByPeriodo(String periodo, Pageable pageable);
    List<ConsolidadoEvaluacionDTO> obtenerConsolidado();
}