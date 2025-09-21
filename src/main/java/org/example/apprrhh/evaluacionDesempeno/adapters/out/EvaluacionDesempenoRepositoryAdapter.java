package org.example.apprrhh.evaluacionDesempeno.adapters.out;

import lombok.RequiredArgsConstructor;
import org.example.apprrhh.evaluacionDesempeno.application.dto.ConsolidadoEvaluacionDTO;
import org.example.apprrhh.evaluacionDesempeno.domain.EvaluacionDesempeno;
import org.example.apprrhh.evaluacionDesempeno.domain.EvaluacionDesempenoRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;


import java.util.*;

@Component
@RequiredArgsConstructor
public class EvaluacionDesempenoRepositoryAdapter implements EvaluacionDesempenoRepository {

    private final EvaluacionDesempenoJpaRepository jpa;

    @Override
    public EvaluacionDesempeno save(EvaluacionDesempeno entity) {
        return jpa.save(entity);
    }

    @Override
    public Optional<EvaluacionDesempeno> findById(Long id) {
        return jpa.findById(id);
    }

    @Override
    public void deleteById(Long id) {
        jpa.deleteById(id);
    }

    @Override
    public Page<EvaluacionDesempeno> findAll(Pageable pageable) {
        return jpa.findAll(pageable);
    }

    @Override
    public Page<EvaluacionDesempeno> findByEmpleado(Long idEmpleado, Pageable pageable) {
        return jpa.findByEmpleado_IdEmpleado(idEmpleado, pageable);
    }

    @Override
    public Page<EvaluacionDesempeno> findByPeriodo(String periodo, Pageable pageable) {
        return jpa.findByPeriodo(periodo, pageable);
    }

    @Override
    public List<ConsolidadoEvaluacionDTO> obtenerConsolidado() {
        return jpa.obtenerConsolidado();
    }
}