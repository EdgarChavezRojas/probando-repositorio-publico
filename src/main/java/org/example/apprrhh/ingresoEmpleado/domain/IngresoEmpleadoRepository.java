package org.example.apprrhh.ingresoEmpleado.domain;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;

public interface IngresoEmpleadoRepository {
    IngresoEmpleado save(IngresoEmpleado ingreso);
    Optional<IngresoEmpleado> findById(Long id);
    void deleteById(Long id);
    Page<IngresoEmpleado> findAll(Pageable pageable);

    // ✅ métodos requeridos
    Page<IngresoEmpleado> findByEmpleado_IdEmpleado(Long idEmpleado, Pageable pageable);
    Page<IngresoEmpleado> findByPeriodo(String periodo, Pageable pageable);
    Optional<IngresoEmpleado> findByEmpleado_IdEmpleadoAndPeriodoAndTipoIngreso_IdTipoIng(Long idEmpleado, String periodo, Long idTipoIng);



    boolean existsById(Long id);
}
