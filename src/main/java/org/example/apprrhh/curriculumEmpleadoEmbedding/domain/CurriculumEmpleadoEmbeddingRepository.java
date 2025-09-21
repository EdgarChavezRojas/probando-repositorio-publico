package org.example.apprrhh.curriculumEmpleadoEmbedding.domain;

import java.util.List;
import java.util.Optional;

public interface CurriculumEmpleadoEmbeddingRepository {
    CurriculumEmpleadoEmbedding save(CurriculumEmpleadoEmbedding embedding);
    Optional<CurriculumEmpleadoEmbedding> findById(Long id);
    List<CurriculumEmpleadoEmbedding> findAll();
    void deleteById(Long id);

    List<CurriculumEmpleadoEmbedding> findByModelo(String modelo);
    List<CurriculumEmpleadoEmbedding> findByCurriculumEmpleadoId(Long idCvEmp);
    // Nuevos métodos
    Optional<CurriculumEmpleadoEmbedding> findByCurriculumEmpleadoIdAndModelo(Long idCvEmp, String modelo);
    void deleteByCurriculumEmpleadoId(Long idCvEmp);

}