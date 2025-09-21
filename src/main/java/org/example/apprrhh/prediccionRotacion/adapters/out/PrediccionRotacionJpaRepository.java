package org.example.apprrhh.prediccionRotacion.adapters.out;

import org.example.apprrhh.prediccionRotacion.domain.PrediccionRotacion;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface PrediccionRotacionJpaRepository extends JpaRepository<PrediccionRotacion, Long> {
    Page<PrediccionRotacion> findByEmpleado_IdEmpleadoOrderByFechaPredDesc(Long empleadoIdEmpleado, Pageable pageable);

    Page<PrediccionRotacion> findByModeloIA_IdModelo(Long idModelo, Pageable pageable);


    Page<PrediccionRotacion> findByEmpleado_IdEmpleadoAndFechaPredBetween(Long empleadoIdEmpleado, LocalDateTime fechaPredAfter, LocalDateTime fechaPredBefore, Pageable pageable);

    @Query("""
        SELECT AVG(pr.probabilidad)\s
        FROM PrediccionRotacion pr\s
        WHERE pr.modeloIA.idModelo = :idModelo
   \s""")
    Double promedioProbabilidadPorModelo(@Param("idModelo") Long idModelo);

    @Query("""
        SELECT p FROM PrediccionRotacion p\s
        WHERE p.probabilidad >= :umbral
        ORDER BY p.probabilidad DESC
   \s""")
    Page<PrediccionRotacion> findEmpleadosEnRiesgo(@Param("umbral") Double umbral, Pageable pageable);

    @Query("""
        SELECT p.modeloIA.idModelo, AVG(p.probabilidad), MAX(p.probabilidad), MIN(p.probabilidad)\s
        FROM PrediccionRotacion p
        GROUP BY p.modeloIA.idModelo
   \s""")
    List<Object[]> obtenerDistribucionPorModelo();

    @Query(value = """
        SELECT e.id_empleado, e.nombre, AVG(pr.probabilidad) as riesgoPromedio
        FROM prediccion_rotacion pr
        JOIN empleado e ON pr.id_empleado = e.id_empleado
        GROUP BY e.id_empleado, e.nombre
    """, nativeQuery = true)
    List<Object[]> consolidadoRiesgoPorEmpleado();


}
