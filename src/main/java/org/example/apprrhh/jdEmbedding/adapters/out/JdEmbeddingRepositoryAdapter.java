package org.example.apprrhh.jdEmbedding.adapters.out;

import lombok.RequiredArgsConstructor;
import org.example.apprrhh.jdEmbedding.domain.JdEmbedding;
import org.example.apprrhh.jdEmbedding.domain.JdEmbeddingRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class JdEmbeddingRepositoryAdapter implements JdEmbeddingRepository {

    private final JdEmbeddingJpaRepository jpaRepository;

    @Override
    public JdEmbedding save(JdEmbedding embedding) {
        return jpaRepository.save(embedding);
    }

    @Override
    public Optional<JdEmbedding> findById(Long id) {
        return jpaRepository.findById(id);
    }

    @Override
    public Page<JdEmbedding> findAll(Pageable pageable) {
        return jpaRepository.findAll(pageable);
    }

    @Override
    public void deleteById(Long id) {
        jpaRepository.deleteById(id);
    }

    @Override
    public Page<JdEmbedding> findByModelo(String modelo, Pageable pageable) {
        return jpaRepository.findByModelo(modelo, pageable);
    }

    @Override
    public void deleteByJobDescriptionIdAndModelo(Long idJd, String modelo) {
        jpaRepository.deleteByJobDescription_IdJobDescriptionAndModelo(idJd, modelo);
    }

    @Override
    public Optional<JdEmbedding> findByJobDescriptionIdAndModelo(Long idJd, String modelo) {
        return jpaRepository.findByJobDescription_IdJobDescriptionAndModelo(idJd, modelo);
    }



}