package org.example.apprrhh.curriculumEmpleado.adapters.out;

import lombok.RequiredArgsConstructor;
import org.example.apprrhh.curriculumEmpleado.domain.CurriculumEmpleado;
import org.example.apprrhh.curriculumEmpleado.domain.CurriculumEmpleadoRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class CurriculumEmpleadoRepositoryAdapter implements CurriculumEmpleadoRepository {

    private final CurriculumEmpleadoJpaRepository jpa;

    @Override
    public CurriculumEmpleado save(CurriculumEmpleado entity) {
        return jpa.save(entity);
    }

    @Override
    public Optional<CurriculumEmpleado> findById(Long id) {
        return jpa.findById(id);
    }

    @Override
    public List<CurriculumEmpleado> findByEmpleadoId(Long empleadoId) {
        return jpa.findByEmpleado_IdEmpleado(empleadoId);
    }

    @Override
    public Optional<CurriculumEmpleado> findActivoByEmpleadoId(Long empleadoId) {
        return jpa.findByEmpleado_IdEmpleadoAndActivoTrue(empleadoId);
    }

    @Override
    public void deleteById(Long id) {
        jpa.deleteById(id);
    }

    @Override
    public boolean existsById(Long id) {
        return jpa.existsById(id);
    }


    @Override
    public boolean existsByEmpleadoIdAndHashSha256(Long empleadoId, String hashSha256) {
        return jpa.existsByEmpleado_IdEmpleadoAndHashSha256(empleadoId, hashSha256);
    }
}