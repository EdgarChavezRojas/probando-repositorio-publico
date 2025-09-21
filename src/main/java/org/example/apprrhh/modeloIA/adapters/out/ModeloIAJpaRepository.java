package org.example.apprrhh.modeloIA.adapters.out;

import org.example.apprrhh.modeloIA.domain.ModeloIA;
import org.example.apprrhh.modeloIA.domain.TipoModelo;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface ModeloIAJpaRepository extends JpaRepository<ModeloIA, Long> {
    boolean existsByNombreAndVersion(String nombre, String version);

    Page<ModeloIA> findByTipo(TipoModelo tipo, Pageable pageable);

    @Query("""
        SELECT m FROM ModeloIA m\s
        WHERE m.fechaEntrenamiento BETWEEN :desde AND :hasta
   \s""")
    Page<ModeloIA> findByPeriodo(LocalDateTime desde, LocalDateTime hasta, Pageable pageable);

    @Query("SELECT m FROM ModeloIA m WHERE m.nombre = :nombre ORDER BY m.fechaEntrenamiento DESC")
    List<ModeloIA> findVersionesByNombre(@Param("nombre") String nombre);


    @Query("SELECT m FROM ModeloIA m ORDER BY m.fechaEntrenamiento DESC")
    Page<ModeloIA> findRecientes(Pageable pageable);

    @Query(value = """
        SELECT tipo,
               COUNT(*) AS total_modelos,
               AVG(CAST(metricas_json ->> 'accuracy' AS DOUBLE PRECISION)) AS promedio_accuracy,
               AVG(CAST(metricas_json ->> 'f1' AS DOUBLE PRECISION)) AS promedio_f1
        FROM modelo_ia
        GROUP BY tipo
        """, nativeQuery = true)
    List<Object[]> obtenerEstadisticasGlobales();

    Optional<ModeloIA> findByNombreAndVersion(String nombre, String version);
}
