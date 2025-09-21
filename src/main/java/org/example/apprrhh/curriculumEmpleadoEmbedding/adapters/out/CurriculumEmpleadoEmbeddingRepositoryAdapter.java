package org.example.apprrhh.curriculumEmpleadoEmbedding.adapters.out;


import lombok.RequiredArgsConstructor;
import org.example.apprrhh.curriculumEmpleadoEmbedding.domain.CurriculumEmpleadoEmbedding;
import org.example.apprrhh.curriculumEmpleadoEmbedding.domain.CurriculumEmpleadoEmbeddingRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class CurriculumEmpleadoEmbeddingRepositoryAdapter implements CurriculumEmpleadoEmbeddingRepository {

    private final CurriculumEmpleadoEmbeddingJpaRepository jpa;

    @Override
    public CurriculumEmpleadoEmbedding save(CurriculumEmpleadoEmbedding embedding) {
        return jpa.save(embedding);
    }

    @Override
    public Optional<CurriculumEmpleadoEmbedding> findById(Long id) {
        return jpa.findById(id);
    }

    @Override
    public List<CurriculumEmpleadoEmbedding> findAll() {
        return jpa.findAll();
    }

    @Override
    public void deleteById(Long id) {
        jpa.deleteById(id);
    }

    @Override
    public List<CurriculumEmpleadoEmbedding> findByModelo(String modelo) {
        return jpa.findByModelo(modelo);
    }

    @Override
    public List<CurriculumEmpleadoEmbedding> findByCurriculumEmpleadoId(Long idCvEmp) {
        return jpa.findByCurriculumEmpleado_IdCvEmp(idCvEmp);
    }

    @Override
    public Optional<CurriculumEmpleadoEmbedding> findByCurriculumEmpleadoIdAndModelo(Long idCvEmp, String modelo) {
        return jpa.findByCurriculumEmpleado_IdCvEmpAndModelo(idCvEmp, modelo);
    }

    @Override
    public void deleteByCurriculumEmpleadoId(Long idCvEmp) {
        jpa.deleteByCurriculumEmpleado_IdCvEmp(idCvEmp);
    }


}