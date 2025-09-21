package org.example.apprrhh.capacitacion.adapters.out;

import lombok.RequiredArgsConstructor;
import org.example.apprrhh.capacitacion.application.dto.ConsolidadoCapacitacionDTO;
import org.example.apprrhh.capacitacion.domain.Capacitacion;
import org.example.apprrhh.capacitacion.domain.CapacitacionRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class CapacitacionRepositoryAdapter implements CapacitacionRepository {

    private final CapacitacionJpaRepository jpa;

    @Override
    public Capacitacion save(Capacitacion entity) {
        return jpa.save(entity);
    }

    @Override
    public Optional<Capacitacion> findById(Long id) {
        return jpa.findById(id);
    }

    @Override
    public void deleteById(Long id) {
        jpa.deleteById(id);
    }

    @Override
    public Page<Capacitacion> findAll(Pageable pageable) {
        return jpa.findAll(pageable);
    }

    @Override
    public Page<Capacitacion> findByEmpleado(Long idEmpleado, Pageable pageable) {
        return jpa.findByEmpleado_IdEmpleado(idEmpleado, pageable);
    }

    @Override
    public Page<Capacitacion> findByCurso(Long idCurso, Pageable pageable) {
        return jpa.findByCurso_IdCurso(idCurso, pageable);
    }

    @Override
    public Page<Capacitacion> findByFechaBetween(LocalDate desde, LocalDate hasta, Pageable pageable) {
        return jpa.findByFechaBetween(desde, hasta, pageable);
    }

    @Override
    public boolean existsByEmpleadoAndCurso(Long idEmpleado, Long idCurso) {
        return jpa.existsByEmpleado_IdEmpleadoAndCurso_IdCurso(idEmpleado, idCurso);
    }

    @Override
    public List<ConsolidadoCapacitacionDTO> obtenerConsolidadoPorEmpleado() {
        return jpa.obtenerConsolidadoPorEmpleado();
    }

    @Override
    public Page<Capacitacion> findByFiltros(Long idCurso, LocalDate desde, LocalDate hasta, Boolean certificado, Pageable pageable) {
        return jpa.findByFiltros(idCurso, desde, hasta, certificado, pageable);
    }
}