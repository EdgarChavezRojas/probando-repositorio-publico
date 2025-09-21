package org.example.apprrhh.salidaEmpleado.adapters.out;

import lombok.RequiredArgsConstructor;
import org.example.apprrhh.salidaEmpleado.domain.SalidaEmpleado;
import org.example.apprrhh.salidaEmpleado.domain.SalidaEmpleadoRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class SalidaEmpleadoRepositoryAdapter implements SalidaEmpleadoRepository {
    private final SalidaEmpleadoJpaRepository jpaRepository;

    @Override
    public SalidaEmpleado save(SalidaEmpleado entity) {
        return jpaRepository.save(entity);
    }

    @Override
    public Optional<SalidaEmpleado> findById(Long id) {
        return jpaRepository.findById(id);
    }

    @Override
    public void deleteById(Long id) {
        jpaRepository.deleteById(id);
    }

    @Override
    public Page<SalidaEmpleado> findAll(Pageable pageable) {
        return jpaRepository.findAll(pageable);
    }

    @Override
    public Page<SalidaEmpleado> findByEmpleado(Long idEmpleado, Pageable pageable) {
        return jpaRepository.findByEmpleado_IdEmpleado(idEmpleado, pageable);
    }

    @Override
    public Page<SalidaEmpleado> findByPeriodo(LocalDate desde, LocalDate hasta, Pageable pageable) {
        return jpaRepository.findByFechaBetween(desde, hasta, pageable);
    }

    @Override
    public Page<SalidaEmpleado> findByAutorizador(Long idUsuario, Pageable pageable) {
        return jpaRepository.findByAutorizadoPor(idUsuario, pageable);
    }

    @Override
    public Long contarSalidasPorEmpleado(Long idEmpleado, LocalDate desde, LocalDate hasta) {
        return jpaRepository.contarSalidasPorEmpleado(idEmpleado, desde, hasta);
    }

    @Override
    public List<Object[]> consolidadoPorAutorizador(LocalDate desde, LocalDate hasta) {
        return jpaRepository.consolidadoPorAutorizador(desde, hasta);
    }

    @Override
    public Long contarSolapamientos(Long idEmpleado, LocalDate fecha, LocalTime horaInicio, LocalTime horaFin, Long idSalida) {
        return jpaRepository.contarSolapamientosExcluyendo(idEmpleado, fecha, horaInicio, horaFin, idSalida);
    }

}
