package org.example.apprrhh.empleadoGrupo.domain;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

public interface EmpleadoGrupoRepository {
    EmpleadoGrupo save(EmpleadoGrupo entity);

    Optional<EmpleadoGrupo> findById(EmpleadoGrupoId id);

    Page<EmpleadoGrupo> findByEmpleadoId(Long idEmpleado, Pageable pageable) ;

    Page<EmpleadoGrupo> findByGrupoId(Long idGrupo, Pageable pageable) ;

    Page<EmpleadoGrupo> findAll(Pageable pageable);

    void deleteById(EmpleadoGrupoId id);

    boolean existsById(EmpleadoGrupoId id);
}
