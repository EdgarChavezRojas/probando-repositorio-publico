package org.example.apprrhh.recomendacionCurso.adapters.out;

import lombok.RequiredArgsConstructor;
import org.example.apprrhh.recomendacionCurso.application.dto.CursoDuracionDTO;
import org.example.apprrhh.recomendacionCurso.domain.RecomendacionCurso;
import org.example.apprrhh.recomendacionCurso.domain.RecomendacionCursoRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@RequiredArgsConstructor
@Component
public class RecomendacionCursoRepositoryAdapter implements RecomendacionCursoRepository {

    private final RecomendacionCursoJpaRepository jpa;

    @Override
    public RecomendacionCurso save(RecomendacionCurso entity) { return jpa.save(entity); }

    @Override
    public Optional<RecomendacionCurso> findById(Long id) { return jpa.findById(id); }

    @Override
    public void deleteById(Long id) { jpa.deleteById(id); }

    @Override
    public Page<RecomendacionCurso> findAll(Pageable pageable) { return jpa.findAll(pageable); }

    @Override
    public Page<RecomendacionCurso> findByEmpleado(Long idEmpleado, Pageable pageable) {
        return jpa.findByEmpleado_IdEmpleado(idEmpleado, pageable);
    }

    @Override
    public Page<RecomendacionCurso> findByCurso(Long idCurso, Pageable pageable) {
        return jpa.findByCurso_IdCurso(idCurso, pageable);
    }

    @Override
    public Page<RecomendacionCurso> findByModelo(Long idModelo, Pageable pageable) {
        return jpa.findByModeloIA_IdModelo(idModelo, pageable);
    }

    @Override
    public List<CursoDuracionDTO> topCursosDuracion() {
        return jpa.topCursosPorDuracion();
    }

    @Override
    public boolean existsById(Long id) {
        return jpa.existsById(id);
    }


    @Override
    public Page<RecomendacionCurso> findByCurso_DuracionHorasBetween(Integer min, Integer max, Pageable pageable) {
        return jpa.findByCurso_DuracionHorasBetween(min, max, pageable);
    }

    @Override
    public Page<RecomendacionCurso> findByFechaBetween(LocalDate desde, LocalDate hasta, Pageable pageable) {
        return jpa.findByFechaBetween(desde, hasta, pageable);
    }

    @Override
    public Page<RecomendacionCurso> findAceptadasByEmpleado(Long idEmpleado, Pageable pageable) {
        return jpa.findAceptadasByEmpleado(idEmpleado, pageable);
    }

    @Override
    public Page<RecomendacionCurso> findRechazadas(Pageable pageable) {
        return jpa.findRechazadas(pageable);
    }
}