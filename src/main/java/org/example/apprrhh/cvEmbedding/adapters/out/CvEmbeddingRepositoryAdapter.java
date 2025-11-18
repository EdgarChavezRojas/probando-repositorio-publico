package org.example.apprrhh.cvEmbedding.adapters.out;

import lombok.RequiredArgsConstructor;
import org.example.apprrhh.cvEmbedding.domain.CvEmbedding;
import org.example.apprrhh.cvEmbedding.domain.CvEmbeddingRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class CvEmbeddingRepositoryAdapter implements CvEmbeddingRepository {

    private final CvEmbeddingJpaRepository jpaRepository;

    @Override
    public CvEmbedding save(CvEmbedding embedding) {
        return jpaRepository.save(embedding);
    }

    @Override
    public Optional<CvEmbedding> findById(Long id) {
        return jpaRepository.findById(id);
    }

    @Override
    public List<CvEmbedding> findAll() {
        return jpaRepository.findAll();
    }

    @Override
    public void deleteById(Long id) {
        jpaRepository.deleteById(id);
    }

    @Override
    public List<CvEmbedding> findByCvId(Long idCv) {
        return jpaRepository.findByCv_IdCv(idCv);
    }

    @Override
    public void deleteByCvIdAndModelo(Long idCv, String modelo) {
        jpaRepository.deleteByCv_IdCvAndModelo(idCv, modelo);
    }

    @Override
    public List<Object[]> searchByModelo(String modelo, float[] queryVector, int k) {
        return jpaRepository.searchByModelo(modelo, queryVector, k);
    }

    @Override
    public Optional<CvEmbedding> findByCvIdAndModelo(Long idCv, String modelo) {
        return jpaRepository.findByCv_IdCvAndModelo(idCv, modelo);
    }

    @Override
    public void deleteByCvId(Long idCv) {
        jpaRepository.deleteByCv_IdCv(idCv);
    }

}