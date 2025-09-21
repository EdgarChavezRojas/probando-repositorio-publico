package org.example.apprrhh.parametroAntiguedad.adapters.out;

import org.example.apprrhh.parametroAntiguedad.domain.ParametroAntiguedad;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;


public interface ParametroAntiguedadJpaRepository extends JpaRepository<ParametroAntiguedad, Long> {

    Page<ParametroAntiguedad> findByVigenciaDesdeLessThanEqualAndVigenciaHastaGreaterThanEqual(LocalDate desde, LocalDate hasta, Pageable pageable);
}
