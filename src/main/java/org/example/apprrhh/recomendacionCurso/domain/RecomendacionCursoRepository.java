package org.example.apprrhh.recomendacionCurso.domain;

import org.example.apprrhh.recomendacionCurso.application.dto.CursoDuracionDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface RecomendacionCursoRepository {
    RecomendacionCurso save(RecomendacionCurso entity);
    Optional<RecomendacionCurso> findById(Long id);
    void deleteById(Long id);
    Page<RecomendacionCurso> findAll(Pageable pageable);
    Page<RecomendacionCurso> findByEmpleado(Long idEmpleado, Pageable pageable);
    Page<RecomendacionCurso> findByCurso(Long idCurso, Pageable pageable);
    Page<RecomendacionCurso> findByModelo(Long idModelo, Pageable pageable);
    List<CursoDuracionDTO> topCursosDuracion();
    boolean existsById(Long id);
    Page<RecomendacionCurso> findByCurso_DuracionHorasBetween(Integer min, Integer max, Pageable pageable);
    Page<RecomendacionCurso> findByFechaBetween(LocalDate desde, LocalDate hasta, Pageable pageable);
    Page<RecomendacionCurso> findAceptadasByEmpleado(Long idEmpleado, Pageable pageable);
    Page<RecomendacionCurso> findRechazadas(Pageable pageable);
}
