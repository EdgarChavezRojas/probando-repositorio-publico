package org.example.apprrhh.empleadoGrupo.adapters.out;

import org.example.apprrhh.empleadoGrupo.domain.EmpleadoGrupo;
import org.example.apprrhh.empleadoGrupo.domain.EmpleadoGrupoId;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EmpleadoGrupoJpaRepository extends JpaRepository<EmpleadoGrupo, EmpleadoGrupoId> {
    Page<EmpleadoGrupo> findByEmpleado_IdEmpleado(Long idEmpleado, Pageable pageable);
    Page<EmpleadoGrupo> findByGrupoPlanilla_IdGrupoPlanilla(Long idGrupoPlanilla, Pageable pageable);
}
