package org.example.apprrhh.parametroAntiguedad.domain;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface ParametroAntiguedadRepository {
    ParametroAntiguedad save(ParametroAntiguedad param);
    Optional<ParametroAntiguedad> findById(Long id);
    Page<ParametroAntiguedad> findAll(Pageable pageable);
    Page<ParametroAntiguedad> findByRangoVigencia(LocalDate desde, LocalDate hasta, Pageable pageable);
    void deleteById(Long id);
}
