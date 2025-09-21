package org.example.apprrhh.prediccionRotacion.adapters.out;

import lombok.RequiredArgsConstructor;
import org.example.apprrhh.prediccionRotacion.domain.PrediccionRotacion;
import org.example.apprrhh.prediccionRotacion.domain.PrediccionRotacionRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class PrediccionRotacionRepositoryAdapter implements PrediccionRotacionRepository {
    private final PrediccionRotacionJpaRepository jpa;

    @Override
    public PrediccionRotacion save(PrediccionRotacion entity) {
        return jpa.save(entity);
    }

    @Override
    public Optional<PrediccionRotacion> findById(Long id) {
        return jpa.findById(id);
    }

    @Override
    public void deleteById(Long id) {
        jpa.deleteById(id);
    }

    @Override
    public Page<PrediccionRotacion> findAll(Pageable pageable) {
        return jpa.findAll(pageable);
    }

    @Override
    public Page<PrediccionRotacion> findByEmpleado(Long idEmpleado, Pageable pageable) {
        return jpa.findByEmpleado_IdEmpleadoOrderByFechaPredDesc(idEmpleado, pageable);
    }

    @Override
    public Page<PrediccionRotacion> findEmpleadosEnRiesgo(Double umbral, Pageable pageable) {
        return jpa.findEmpleadosEnRiesgo(umbral, pageable);
    }

    @Override
    public List<Object[]> consolidadoRiesgoPorEmpleado() {
        return jpa.consolidadoRiesgoPorEmpleado();
    }

    @Override
    public Double promedioProbabilidadPorModelo(Long idModelo) {
        return jpa.promedioProbabilidadPorModelo(idModelo);
    }

    @Override
    public List<Object[]> obtenerDistribucionPorModelo() {
        return jpa.obtenerDistribucionPorModelo();
    }

    @Override
    public Page<PrediccionRotacion> findByModeloIA_IdModelo(Long idModelo, Pageable pageable) {
        return jpa.findByModeloIA_IdModelo(idModelo, pageable);
    }

    @Override
    public Page<PrediccionRotacion> findByFechaPredBetween(Long idEmpleado,LocalDateTime desde, LocalDateTime hasta, Pageable pageable) {
        return jpa.findByEmpleado_IdEmpleadoAndFechaPredBetween(idEmpleado,desde, hasta, pageable);
    }

    @Override
    public boolean existsById(Long id) {
        return jpa.existsById(id);
    }


}
