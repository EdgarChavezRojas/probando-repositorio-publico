package org.example.apprrhh.parametroAntiguedad.adapters.out;

import lombok.RequiredArgsConstructor;
import org.example.apprrhh.parametroAntiguedad.domain.ParametroAntiguedad;
import org.example.apprrhh.parametroAntiguedad.domain.ParametroAntiguedadRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class ParametroAntiguedadRepositoryAdapter implements ParametroAntiguedadRepository {
    private final ParametroAntiguedadJpaRepository jpa;

    @Override
    public ParametroAntiguedad save(ParametroAntiguedad param) {
        return jpa.save(param);
    }

    @Override
    public Optional<ParametroAntiguedad> findById(Long id) {
        return jpa.findById(id);
    }

    @Override
    public Page<ParametroAntiguedad> findAll(Pageable pageable) {
        return jpa.findAll(pageable);
    }

    @Override
    public Page<ParametroAntiguedad> findByRangoVigencia(LocalDate desde, LocalDate hasta, Pageable pageable) {
        return jpa.findByVigenciaDesdeLessThanEqualAndVigenciaHastaGreaterThanEqual(desde, hasta, pageable);
    }

    @Override
    public void deleteById(Long id) {
        jpa.deleteById(id);
    }
}
