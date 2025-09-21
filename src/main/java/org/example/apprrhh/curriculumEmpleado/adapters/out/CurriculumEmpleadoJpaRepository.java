package org.example.apprrhh.curriculumEmpleado.adapters.out;

import org.example.apprrhh.curriculumEmpleado.domain.CurriculumEmpleado;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CurriculumEmpleadoJpaRepository extends JpaRepository<CurriculumEmpleado, Long> {
    List<CurriculumEmpleado> findByEmpleado_IdEmpleado(Long empleadoId);
    Optional<CurriculumEmpleado> findByEmpleado_IdEmpleadoAndActivoTrue(Long empleadoId);
    boolean existsByEmpleado_IdEmpleadoAndHashSha256(Long empleadoId, String hashSha256);
}
