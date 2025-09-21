package org.example.apprrhh.justificacion.adapters.out;

import org.example.apprrhh.justificacion.domain.EstadoJustificacion;
import org.example.apprrhh.justificacion.domain.Justificacion;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface JustificacionJpaRepository extends JpaRepository<Justificacion,Long> {
    Page<Justificacion> findByEmpleado_IdEmpleado(Long idEmpleado, Pageable pageable);
    Page<Justificacion> findByEstado(EstadoJustificacion estado, Pageable pageable);
    Page<Justificacion> findByEmpleado_IdEmpleadoAndEstado(Long empleado, EstadoJustificacion estado, Pageable pageable);
}
