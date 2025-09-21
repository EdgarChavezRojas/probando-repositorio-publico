package org.example.apprrhh.jornadaDiaria.adapters.out;

import org.example.apprrhh.jornadaDiaria.domain.JornadaDiaria;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface JornadaDiariaJpaRepository extends JpaRepository<JornadaDiaria
        ,Long> {
    Optional<JornadaDiaria> findByEmpleado_IdEmpleadoAndFecha(Long empleadoIdEmpleado, LocalDate fecha);
    Page<JornadaDiaria> findByEmpleado_IdEmpleadoAndFechaBetween(Long empleadoIdEmpleado, LocalDate fecha1, LocalDate fecha2, Pageable pageable);
}
