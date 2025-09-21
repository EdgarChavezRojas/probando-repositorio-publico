package org.example.apprrhh.marcacion.adapters.out;

import org.example.apprrhh.marcacion.domain.Marcacion;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface MarcacionJpaRepository extends JpaRepository<Marcacion, Long> {
    List<Marcacion> findByEmpleado_IdEmpleadoAndFecha(Long empleadoId, LocalDate fecha);
    Page<Marcacion> findByEmpleado_IdEmpleadoAndFechaBetween(Long empleadoId, LocalDate desde, LocalDate hasta, Pageable pageable);
}
