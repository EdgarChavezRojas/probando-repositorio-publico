package org.example.apprrhh.analisisSentimiento.adapters.out;

import lombok.RequiredArgsConstructor;
import org.example.apprrhh.analisisSentimiento.domain.AnalisisSentimiento;
import org.example.apprrhh.analisisSentimiento.domain.AnalisisSentimientoRepository;
import org.example.apprrhh.analisisSentimiento.domain.OrigenSentimiento;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class AnalisisSentimientoRepositoryAdapter implements AnalisisSentimientoRepository {

    private final AnalisisSentimientoJpaRepository jpa;

    @Override
    public AnalisisSentimiento save(AnalisisSentimiento entity) { return jpa.save(entity); }

    @Override
    public Optional<AnalisisSentimiento> findById(Long id) { return jpa.findById(id); }

    @Override
    public void deleteById(Long id) { jpa.deleteById(id); }

    @Override
    public Page<AnalisisSentimiento> findAll(Pageable pageable) { return jpa.findAll(pageable); }

    @Override
    public Page<AnalisisSentimiento> findByEmpleado(Long idEmpleado, Pageable pageable) {
        return jpa.findByEmpleado_IdEmpleado(idEmpleado, pageable);
    }

    @Override
    public List<Object[]> estadisticasPorOrigen() { return jpa.estadisticasPorOrigen(); }

    @Override
    public List<Object[]> tendenciaDiaria() { return jpa.tendenciaDiaria(); }

    @Override
    public Page<AnalisisSentimiento> findByOrigen(OrigenSentimiento origen, Pageable pageable) {
        return jpa.findByOrigen(origen, pageable);
    }

    @Override
    public Page<AnalisisSentimiento> findByRangoFechas(LocalDateTime desde, LocalDateTime hasta, Pageable pageable) {
        return jpa.findByRangoFechas(desde, hasta, pageable);
    }
}