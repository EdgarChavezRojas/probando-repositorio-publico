package org.example.apprrhh.reglaAsistencia.domain;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

public interface ReglaAsistenciaRepository {
    ReglaAsistencia save(ReglaAsistencia regla);
    Optional<ReglaAsistencia> findById(Long id);
    Page<ReglaAsistencia> findAll(Pageable pageable);
    void deleteById(Long id);
}
