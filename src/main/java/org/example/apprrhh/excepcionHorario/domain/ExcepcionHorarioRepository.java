package org.example.apprrhh.excepcionHorario.domain;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

public interface ExcepcionHorarioRepository {
    ExcepcionHorario save(ExcepcionHorario exc);
    Optional<ExcepcionHorario> findById(Long id);
    Page<ExcepcionHorario> findAll(Pageable pageable);
    void deleteById(Long id);
}