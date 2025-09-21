package org.example.apprrhh.recomendacionCurso.adapters.out;

import org.example.apprrhh.recomendacionCurso.application.dto.CursoDuracionDTO;
import org.example.apprrhh.recomendacionCurso.domain.RecomendacionCurso;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDate;
import java.util.List;

public interface RecomendacionCursoJpaRepository extends JpaRepository<RecomendacionCurso, Long> {
    Page<RecomendacionCurso> findByEmpleado_IdEmpleado(Long idEmpleado, Pageable pageable);

    Page<RecomendacionCurso> findByCurso_IdCurso(Long idCurso, Pageable pageable);
    Page<RecomendacionCurso> findByCurso_DuracionHorasBetween(Integer min, Integer max, Pageable pageable);
    Page<RecomendacionCurso> findByModeloIA_IdModelo(Long idModelo, Pageable pageable);
    Page<RecomendacionCurso> findByFechaBetween(LocalDate desde, LocalDate hasta, Pageable pageable);
    @Query("""
    SELECT new org.example.apprrhh.recomendacionCurso.application.dto.CursoDuracionDTO(
        c.idCurso, c.titulo, c.duracionHoras
    )
    FROM RecomendacionCurso r
    JOIN r.curso c
    GROUP BY c.idCurso, c.titulo, c.duracionHoras
    ORDER BY c.duracionHoras DESC
""")
    List<CursoDuracionDTO> topCursosPorDuracion();

    @Query("""
        SELECT r FROM RecomendacionCurso r
        WHERE r.empleado.idEmpleado = :idEmpleado
        AND r.aceptada = true
    """)
    Page<RecomendacionCurso> findAceptadasByEmpleado(Long idEmpleado, Pageable pageable);

    @Query("""
        SELECT r FROM RecomendacionCurso r
        WHERE r.aceptada = false
    """)
    Page<RecomendacionCurso> findRechazadas(Pageable pageable);
}
