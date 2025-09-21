package org.example.apprrhh.contrato.adapters.out;

import lombok.NonNull;
import org.example.apprrhh.contrato.domain.Contrato;
import org.example.apprrhh.contrato.domain.EstadoContrato;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;


public interface ContratoJpaRepository extends JpaRepository<Contrato, Long> {
    // Buscar por nombre del empleado (join implícito por la relación)
    @Query("""
           SELECT c
           FROM Contrato c
           WHERE LOWER(c.empleado.nroDoc) LIKE LOWER(CONCAT('%', :dato, '%'))
              OR LOWER(c.empleado.estado) LIKE LOWER(CONCAT('%', :dato, '%'))
           """)
    Page<Contrato> findByEmpleadoDato(@Param("dato") String dato, Pageable pageable);

    Page<Contrato> findByEmpleado_IdEmpleado(Long empleadoIdEmpleado, Pageable pageable);

    Page<Contrato> findByEstado(EstadoContrato estado, Pageable pageable);

    @Query("""
       SELECT c
       FROM Contrato c
       WHERE c.estado = 'VIGENTE'
         AND c.fechaFin IS NOT NULL
         AND c.fechaFin <= :limite
       """)
    Page<Contrato> findPorVencerHasta(@Param("limite") LocalDate limite, Pageable pageable);
    boolean existsById(@NonNull Long idContrato);
}
