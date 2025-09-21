package org.example.apprrhh.capacitacion.adapters.out;

import org.example.apprrhh.capacitacion.application.dto.ConsolidadoCapacitacionDTO;
import org.example.apprrhh.capacitacion.domain.Capacitacion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;


import java.time.LocalDate;
import java.util.List;

public interface CapacitacionJpaRepository extends JpaRepository<Capacitacion, Long> {
    Page<Capacitacion> findByEmpleado_IdEmpleado(Long idEmpleado, Pageable pageable);

    Page<Capacitacion> findByCurso_IdCurso(Long idCurso, Pageable pageable);

    Page<Capacitacion> findByFechaBetween(LocalDate desde, LocalDate hasta, Pageable pageable);

    boolean existsByEmpleado_IdEmpleadoAndCurso_IdCurso(Long idEmpleado, Long idCurso);

    @Query("""
        SELECT new org.example.apprrhh.capacitacion.application.dto.ConsolidadoCapacitacionDTO(
            c.empleado.idEmpleado,
            c.empleado.nroDoc,
            COUNT(c),
            SUM(CASE WHEN c.certificado = true THEN 1 ELSE 0 END),
            AVG(c.resultado)
        )
        FROM Capacitacion c
        GROUP BY c.empleado.idEmpleado, c.empleado.nroDoc
    """)
    List<ConsolidadoCapacitacionDTO> obtenerConsolidadoPorEmpleado();

    // Filtro avanzado
    @Query("""
        SELECT c FROM Capacitacion c
        WHERE (:idCurso IS NULL OR c.curso.idCurso = :idCurso)
          AND (:desde IS NULL OR c.fecha >= :desde)
          AND (:hasta IS NULL OR c.fecha <= :hasta)
          AND (:certificado IS NULL OR c.certificado = :certificado)
    """)
    Page<Capacitacion> findByFiltros(
            @Param("idCurso") Long idCurso,
            @Param("desde") LocalDate desde,
            @Param("hasta") LocalDate hasta,
            @Param("certificado") Boolean certificado,
            Pageable pageable
    );
}
