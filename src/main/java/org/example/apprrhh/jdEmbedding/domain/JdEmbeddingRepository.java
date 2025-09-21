package org.example.apprrhh.jdEmbedding.domain;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

public interface JdEmbeddingRepository {
    JdEmbedding save(JdEmbedding embedding);
    Optional<JdEmbedding> findById(Long id);
    Page<JdEmbedding> findAll(Pageable pageable);
    void deleteById(Long id);

    Page<JdEmbedding> findByModelo(String modelo, Pageable pageable);
    void deleteByJobDescriptionIdAndModelo(Long idJd, String modelo);

    Optional<JdEmbedding> findByJobDescriptionIdAndModelo(Long idJd, String modelo);


}
