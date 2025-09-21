package org.example.apprrhh.empleadoGrupo.adapters.out;

import lombok.RequiredArgsConstructor;
import org.example.apprrhh.empleadoGrupo.domain.EmpleadoGrupo;
import org.example.apprrhh.empleadoGrupo.domain.EmpleadoGrupoId;
import org.example.apprrhh.empleadoGrupo.domain.EmpleadoGrupoRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class EmpleadoGrupoRepositoryAdapter implements EmpleadoGrupoRepository {

    private final EmpleadoGrupoJpaRepository jpa;

    @Override
    public EmpleadoGrupo save(EmpleadoGrupo entity) {
        return jpa.save(entity);
    }

    @Override
    public Optional<EmpleadoGrupo> findById(EmpleadoGrupoId id) {
        return jpa.findById(id);
    }

    @Override
    public Page<EmpleadoGrupo> findByEmpleadoId(Long idEmpleado, Pageable pageable) {
        return jpa.findByEmpleado_IdEmpleado(idEmpleado, pageable);
    }

    @Override
    public Page<EmpleadoGrupo> findByGrupoId(Long idGrupo, Pageable pageable) {
        return jpa.findByGrupoPlanilla_IdGrupoPlanilla(idGrupo, pageable);
    }

    @Override
    public Page<EmpleadoGrupo> findAll(Pageable pageable) {
        return jpa.findAll(pageable);
    }

    @Override
    public void deleteById(EmpleadoGrupoId id) {
        jpa.deleteById(id);
    }

    @Override
    public boolean existsById(EmpleadoGrupoId id) {
        return jpa.existsById(id);
    }
}