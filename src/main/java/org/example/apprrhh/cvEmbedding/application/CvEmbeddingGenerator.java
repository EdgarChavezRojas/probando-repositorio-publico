package org.example.apprrhh.cvEmbedding.application;



import lombok.RequiredArgsConstructor;
import org.example.apprrhh.cv.domain.CvRepository;
import org.example.apprrhh.cvEmbedding.domain.CvEmbedding;
import org.example.apprrhh.cvEmbedding.domain.CvEmbeddingRepository;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.concurrent.ThreadLocalRandom;

/**
 * Componente "trabajador" aislado para manejar la lógica de generación
 * de embeddings de forma asíncrona y transaccional.
 * Esto resuelve el problema de auto-inyección (@Lazy) en CvEmbeddingService.
 */
@Component
@RequiredArgsConstructor
public class CvEmbeddingGenerator {

    private final CvEmbeddingRepository repository;
    private final CvRepository cvRepository;


    @Async // Se ejecuta en un pool de hilos separado
    @Transactional(propagation = Propagation.REQUIRES_NEW) // Se ejecuta en su propia transacción
    public void generarEmbeddingAsync(Long idCv, String modelo) {
        // 1. Validar y normalizar entrada
        var cv = cvRepository.findById(idCv)
                .orElseThrow(() -> new IllegalArgumentException("CV no encontrado: %d".formatted(idCv)));
        String modelName = (modelo != null && !modelo.isBlank()) ? modelo : "default-model";

        // 2. Lógica de idempotencia (evitar trabajo duplicado)
        var existingOpt = repository.findByCvIdAndModelo(idCv, modelName);
        if (existingOpt.isPresent()) {
            var existing = existingOpt.get();
            if (cv.getHashSha256().equals(existing.getCvHashSha256())) {
                // Ya existe y el hash no cambió, no hacer nada.
                return;
            }
            // El hash cambió, eliminar el embedding obsoleto.
            repository.deleteById(existing.getIdEmbedding());
        }

        // 3. Simular la generación del vector (lógica de negocio)
        // (En un caso real, aquí iría la llamada a la API de OpenAI, etc.)
        float[] vector = new float[768];
        ThreadLocalRandom rnd = ThreadLocalRandom.current();
        for (int i = 0; i < vector.length; i++) vector[i] = rnd.nextFloat();

        // 4. Construir y guardar la nueva entidad
        CvEmbedding emb = CvEmbedding.builder()
                .cv(cv)
                .modelo(modelName)
                .dim(vector.length)
                .vector(vector)
                .cvHashSha256(cv.getHashSha256())
                .build();
        repository.save(emb);
    }
}