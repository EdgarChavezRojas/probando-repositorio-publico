package org.example.apprrhh.horarioEmpleado.domain;


import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

public interface HorarioEmpleadoRepository {
    HorarioEmpleado save(HorarioEmpleado horario);
    Optional<HorarioEmpleado> findById(Long id);
    Page<HorarioEmpleado> findAll(Pageable pageable
    );
    void deleteById(Long id);
}