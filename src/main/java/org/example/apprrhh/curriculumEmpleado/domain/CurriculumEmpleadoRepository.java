package org.example.apprrhh.curriculumEmpleado.domain;

import java.util.List;
import java.util.Optional;

public interface CurriculumEmpleadoRepository {
    CurriculumEmpleado save(CurriculumEmpleado entity);
    Optional<CurriculumEmpleado> findById(Long id);
    List<CurriculumEmpleado> findByEmpleadoId(Long empleadoId);
    Optional<CurriculumEmpleado> findActivoByEmpleadoId(Long empleadoId);
    void deleteById(Long id);
    boolean existsById(Long id);

    boolean existsByEmpleadoIdAndHashSha256(Long empleadoId, String hashSha256);
}
