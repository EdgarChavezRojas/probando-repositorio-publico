package org.example.apprrhh.jdEmbedding.adapters.out;

import org.example.apprrhh.jdEmbedding.domain.JdEmbedding;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface JdEmbeddingJpaRepository extends JpaRepository<JdEmbedding, Long> {
    Page<JdEmbedding> findByModelo(String modelo, Pageable pageable);
    void deleteByJobDescription_IdJobDescriptionAndModelo(Long idJd, String modelo);

    Optional<JdEmbedding> findByJobDescription_IdJobDescriptionAndModelo(Long idJd, String modelo);


}
