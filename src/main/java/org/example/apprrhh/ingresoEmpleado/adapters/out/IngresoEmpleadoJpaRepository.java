package org.example.apprrhh.ingresoEmpleado.adapters.out;

import org.example.apprrhh.ingresoEmpleado.domain.IngresoEmpleado;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface IngresoEmpleadoJpaRepository extends JpaRepository<IngresoEmpleado,Long> {
    Page<IngresoEmpleado> findByEmpleado_IdEmpleado(Long idEmpleado, Pageable pageable);

    Page<IngresoEmpleado> findByPeriodo(String periodo, Pageable pageable);

    Optional<IngresoEmpleado> findByEmpleado_IdEmpleadoAndPeriodoAndTipoIngreso_IdTipoIng(
            Long idEmpleado, String periodo, Long idTipoIng
    );


}
