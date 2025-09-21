package org.example.apprrhh.calendarioLaboral.adapters.out;

import org.example.apprrhh.calendarioLaboral.domain.CalendarioLaboral;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;


public interface CalendarioLaboralJpaRepository extends JpaRepository<CalendarioLaboral, Long> {
    Page<CalendarioLaboral> findByVigenteDesdeBeforeAndVigenteHastaAfter(LocalDate desde, LocalDate hasta, Pageable pageable);

}
