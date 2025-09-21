package org.example.apprrhh.cvEmbedding.domain;

import java.util.List;
import java.util.Optional;

public interface CvEmbeddingRepository {
    CvEmbedding save(CvEmbedding embedding);
    Optional<CvEmbedding> findById(Long id);
    List<CvEmbedding> findAll();
    void deleteById(Long id);

    List<CvEmbedding> findByCvId(Long idCv);
    void deleteByCvIdAndModelo(Long idCv, String modelo);
    List<Object[]> searchByModelo(String modelo, float[] queryVector, int k);

    Optional<CvEmbedding> findByCvIdAndModelo(Long idCv, String modelo);
    void deleteByCvId(Long idCv);
}