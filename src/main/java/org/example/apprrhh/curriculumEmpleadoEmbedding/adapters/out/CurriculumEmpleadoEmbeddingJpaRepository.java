package org.example.apprrhh.curriculumEmpleadoEmbedding.adapters.out;

import org.example.apprrhh.curriculumEmpleadoEmbedding.domain.CurriculumEmpleadoEmbedding;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CurriculumEmpleadoEmbeddingJpaRepository extends JpaRepository<CurriculumEmpleadoEmbedding, Long> {
    List<CurriculumEmpleadoEmbedding> findByModelo(String modelo);


    List<CurriculumEmpleadoEmbedding> findByCurriculumEmpleado_IdCvEmp(Long idCvEmp);

    Optional<CurriculumEmpleadoEmbedding> findByCurriculumEmpleado_IdCvEmpAndModelo(Long idCvEmp, String modelo);

    void deleteByCurriculumEmpleado_IdCvEmp(Long idCvEmp);
}
