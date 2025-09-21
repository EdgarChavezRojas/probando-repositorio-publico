package org.example.apprrhh.cvEmbedding.application;

import lombok.RequiredArgsConstructor;
import org.example.apprrhh.cv.domain.CvRepository;
import org.example.apprrhh.cvEmbedding.domain.CvEmbedding;
import org.example.apprrhh.cvEmbedding.domain.CvEmbeddingRepository;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.concurrent.ThreadLocalRandom;

@Service
@RequiredArgsConstructor
@Transactional
public class CvEmbeddingService {

    private final CvEmbeddingRepository repository;
    private final CvRepository cvRepository;

    @Async
    public void generarEmbeddingAsync(Long idCv, String modelo) {
        var cv = cvRepository.findById(idCv)
                .orElseThrow(() -> new IllegalArgumentException("CV no encontrado"));
        String modelName = (modelo != null && !modelo.isBlank()) ? modelo : "default-model";

        // Evitar duplicado (cv, modelo) y saltar si hash no cambió
        repository.findByCvIdAndModelo(idCv, modelName).ifPresent(existing -> {
            if (cv.getHashSha256().equals(existing.getCvHashSha256())) {
                throw new SkipEmbedding(); // control interno
            }
            repository.deleteById(existing.getIdEmbedding());
        });

        float[] vector = new float[768];
        ThreadLocalRandom rnd = ThreadLocalRandom.current();
        for (int i = 0; i < vector.length; i++) vector[i] = rnd.nextFloat();

        CvEmbedding emb = CvEmbedding.builder()
                .cv(cv)
                .modelo(modelName)
                .dim(vector.length)
                .vector(vector)
                .cvHashSha256(cv.getHashSha256())
                .build();
        try {
            repository.save(emb);
        } catch (SkipEmbedding ignored) { }
    }

    @Async
    public void regenerarEmbeddings(Long idCv, String modelo) {
        var cv = cvRepository.findById(idCv)
                .orElseThrow(() -> new IllegalArgumentException("CV no encontrado"));
        String hash = cv.getHashSha256();
        if (modelo != null && !modelo.isBlank()) {
            repository.findByCvIdAndModelo(idCv, modelo).ifPresentOrElse(existing -> {
                if (!hash.equals(existing.getCvHashSha256())) {
                    repository.deleteById(existing.getIdEmbedding());
                    generarEmbeddingAsync(idCv, modelo);
                }
            }, () -> generarEmbeddingAsync(idCv, modelo));
            return;
        }
        var existentes = repository.findByCvId(idCv);
        if (existentes.isEmpty()) {
            generarEmbeddingAsync(idCv, null);
            return;
        }
        existentes.forEach(e -> {
            if (!hash.equals(e.getCvHashSha256())) {
                repository.deleteById(e.getIdEmbedding());
                generarEmbeddingAsync(idCv, e.getModelo());
            }
        });
    }

    public void eliminarEmbeddingsPorCv(Long idCv) {
        repository.deleteByCvId(idCv);
    }


    static class SkipEmbedding extends RuntimeException { }
}