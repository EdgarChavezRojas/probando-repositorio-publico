package org.example.apprrhh.jdEmbedding.application;

import lombok.RequiredArgsConstructor;
import org.example.apprrhh.jdEmbedding.domain.JdEmbedding;
import org.example.apprrhh.jdEmbedding.domain.JdEmbeddingRepository;
import org.example.apprrhh.jdEmbedding.infrastructure.JdEmbeddingException;
import org.example.apprrhh.jobDescription.domain.JobDescriptionRepository;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class JobDescriptionEmbeddingService {

    private final JdEmbeddingRepository repository;
    private final JobDescriptionRepository jdRepository;

    @Async
    public void generarEmbeddingAsync(Long idJobDescription, String modelo) {
        if (idJobDescription == null || idJobDescription <= 0) return;
        var jd = jdRepository.findById(idJobDescription)
                .orElseThrow(() -> new JdEmbeddingException("JobDescription no encontrado"));
        String modelName = (modelo != null && !modelo.isBlank()) ? modelo : "default-model";

        // Eliminar embedding previo si existe para ese modelo
        repository.findByJobDescriptionIdAndModelo(idJobDescription, modelName)
                .ifPresent(existing -> repository.deleteByJobDescriptionIdAndModelo(idJobDescription, modelName));

        float[] vector = randomFloatArray();
        JdEmbedding emb = JdEmbedding.builder()
                .jobDescription(jd)
                .modelo(modelName)
                .dim(vector.length)
                .vector(vector)
                .build();
        repository.save(emb);
    }

    private float[] randomFloatArray() {
        float[] v = new float[768];
        java.util.concurrent.ThreadLocalRandom rnd = java.util.concurrent.ThreadLocalRandom.current();
        for (int i = 0; i < 768; i++) v[i] = rnd.nextFloat();
        return v;
    }
}
