package org.example.apprrhh.ingresoEmpleado.adapters.out;

import lombok.RequiredArgsConstructor;
import org.example.apprrhh.ingresoEmpleado.domain.IngresoEmpleado;
import org.example.apprrhh.ingresoEmpleado.domain.IngresoEmpleadoRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class IngresoEmpleadoRepositoryAdapter implements IngresoEmpleadoRepository {

    private final IngresoEmpleadoJpaRepository jpa;

    @Override public IngresoEmpleado save(IngresoEmpleado ingreso) { return jpa.save(ingreso); }
    @Override public Optional<IngresoEmpleado> findById(Long id) { return jpa.findById(id); }
    @Override public void deleteById(Long id) { jpa.deleteById(id); }
    @Override public Page<IngresoEmpleado> findAll(Pageable pageable) { return jpa.findAll(pageable); }

    @Override
    public Page<IngresoEmpleado> findByEmpleado_IdEmpleado(Long idEmpleado, Pageable pageable) {
        return jpa.findByEmpleado_IdEmpleado(idEmpleado, pageable);
    }

    @Override
    public Page<IngresoEmpleado> findByPeriodo(String periodo, Pageable pageable) {
        return jpa.findByPeriodo(periodo, pageable);
    }

    @Override
    public Optional<IngresoEmpleado> findByEmpleado_IdEmpleadoAndPeriodoAndTipoIngreso_IdTipoIng(Long idEmpleado, String periodo, Long idTipoIng) {
        return jpa.findByEmpleado_IdEmpleadoAndPeriodoAndTipoIngreso_IdTipoIng(idEmpleado, periodo, idTipoIng);
    }

    @Override
    public boolean existsById(Long id) {
        return jpa.existsById(id);
    }

}