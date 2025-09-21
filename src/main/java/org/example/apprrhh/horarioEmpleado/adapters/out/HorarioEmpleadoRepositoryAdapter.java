package org.example.apprrhh.horarioEmpleado.adapters.out;

import lombok.RequiredArgsConstructor;
import org.example.apprrhh.horarioEmpleado.domain.HorarioEmpleado;
import org.example.apprrhh.horarioEmpleado.domain.HorarioEmpleadoRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class HorarioEmpleadoRepositoryAdapter implements HorarioEmpleadoRepository {

    private final HorarioEmpleadoJpaRepository jpa;

    @Override
    public HorarioEmpleado save(HorarioEmpleado horario) {
        return jpa.save(horario);
    }

    @Override
    public Optional<HorarioEmpleado> findById(Long id) {
        return jpa.findById(id);
    }

    @Override
    public Page<HorarioEmpleado> findAll(Pageable pageable) {
        return jpa.findAll(pageable);
    }

    @Override
    public void deleteById(Long id) {
        jpa.deleteById(id);
    }
}