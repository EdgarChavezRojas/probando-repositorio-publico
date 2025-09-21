package org.example.apprrhh.reglaAsistencia.adapters.out;

import lombok.RequiredArgsConstructor;
import org.example.apprrhh.reglaAsistencia.domain.ReglaAsistencia;
import org.example.apprrhh.reglaAsistencia.domain.ReglaAsistenciaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class ReglaAsistenciaRepositoryAdapter implements ReglaAsistenciaRepository {
    private final ReglaAsistenciaJpaRepository jpa;

    @Override
    public ReglaAsistencia save(ReglaAsistencia regla) {
        return jpa.save(regla);
    }

    @Override
    public Optional<ReglaAsistencia> findById(Long id) {
        return jpa.findById(id);
    }

    @Override
    public Page<ReglaAsistencia> findAll(Pageable pageable) {
        return jpa.findAll(pageable);
    }

    @Override
    public void deleteById(Long id) {
        jpa.deleteById(id);
    }
}
