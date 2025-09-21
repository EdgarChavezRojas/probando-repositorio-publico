package org.example.apprrhh.calendarioLaboral.adapters.out;

import lombok.RequiredArgsConstructor;
import org.example.apprrhh.calendarioLaboral.domain.CalendarioLaboral;
import org.example.apprrhh.calendarioLaboral.domain.CalendarioLaboralRepository;
import org.springframework.cglib.core.Local;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class CalendarioLaboralRepositoryAdapter implements CalendarioLaboralRepository {
    private final CalendarioLaboralJpaRepository jpa;

    @Override
    public CalendarioLaboral save(CalendarioLaboral calendario) {
        return jpa.save(calendario);
    }

    @Override
    public Optional<CalendarioLaboral> findById(Long id) {
        return jpa.findById(id);
    }

    @Override
    public Page<CalendarioLaboral> findVigentes(LocalDate desde, LocalDate hasta, Pageable pageable) {
        return jpa.findByVigenteDesdeBeforeAndVigenteHastaAfter(desde, hasta, pageable);
    }

    @Override
    public Page<CalendarioLaboral> findAll(Pageable pageable) {
        return jpa.findAll(pageable);
    }

    @Override
    public void deleteById(Long id) {
        jpa.deleteById(id);
    }
}
