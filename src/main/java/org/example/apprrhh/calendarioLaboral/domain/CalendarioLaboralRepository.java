package org.example.apprrhh.calendarioLaboral.domain;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface CalendarioLaboralRepository {
    CalendarioLaboral save(CalendarioLaboral calendario);
    Optional<CalendarioLaboral> findById(Long id);
    Page<CalendarioLaboral> findVigentes(LocalDate desde,LocalDate hasta ,Pageable pageable);
    Page<CalendarioLaboral> findAll(Pageable pageable);
    void deleteById(Long id);
}
