package org.example.apprrhh.curriculumEmpleadoEmbedding.application;


import lombok.RequiredArgsConstructor;
import org.example.apprrhh.curriculumEmpleado.domain.CurriculumEmpleadoRepository;
import org.example.apprrhh.curriculumEmpleadoEmbedding.domain.CurriculumEmpleadoEmbedding;
import org.example.apprrhh.curriculumEmpleadoEmbedding.domain.CurriculumEmpleadoEmbeddingRepository;
import org.example.apprrhh.curriculumEmpleadoEmbedding.infrastructure.CurriculumEmpleadoEmbeddingException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.concurrent.ThreadLocalRandom;

@Component
@RequiredArgsConstructor
public class CurriculumEmpleadoEmbeddingGenerator {

    private static final Logger log = LoggerFactory.getLogger(CurriculumEmpleadoEmbeddingGenerator.class);

    private final CurriculumEmpleadoEmbeddingRepository repository;
    private final CurriculumEmpleadoRepository cvRepository;

    /**
     * Genera el embedding de forma asíncrona y en una transacción nueva e independiente.
     * Esto asegura que la lógica de "delete-then-save" sea atómica.
     */
    @Async
    @Transactional(propagation = Propagation.REQUIRES_NEW) // Cada embedding se genera en su propia transacción
    public void generarEmbeddingAsync(Long idCvEmp, String modelo) {
        log.info("[EMBEDDING] Iniciando generación de embedding para idCvEmp={}, modelo={}", idCvEmp, modelo);
        try {
            var cv = cvRepository.findById(idCvEmp)
                    .orElseThrow(() -> new CurriculumEmpleadoEmbeddingException("CV empleado no encontrado"));
            String modelName = (modelo != null && !modelo.isBlank()) ? modelo : "default-model";

            var existingOpt = repository.findByCurriculumEmpleadoIdAndModelo(idCvEmp, modelName);
            if (existingOpt.isPresent()) {
                var existing = existingOpt.get();
                if (cv.getHashSha256().equals(existing.getCvHashSha256())) {
                    log.info("[EMBEDDING] No hay cambios en el CV, no se regenera embedding");
                    return; // Éxito, no hay nada que hacer
                }
                log.info("[EMBEDDING] Eliminando embedding previo id={}", existing.getIdCurriculumEmpleadoEmbedding());
                repository.deleteById(existing.getIdCurriculumEmpleadoEmbedding());
            }
            float[] vector = new float[768];
            ThreadLocalRandom rnd = ThreadLocalRandom.current();
            for (int i = 0; i < vector.length; i++) {
                vector[i] = rnd.nextFloat();
            }

            CurriculumEmpleadoEmbedding emb = CurriculumEmpleadoEmbedding.builder()
                    .curriculumEmpleado(cv)
                    .modelo(modelName)
                    .dim(vector.length)
                    .vector(vector)
                    .cvHashSha256(cv.getHashSha256())
                    .build();

            repository.save(emb);
            log.info("[EMBEDDING] Embedding guardado correctamente para idCvEmp={}, modelo={}", idCvEmp, modelName);


        } catch (Exception e) {
            // Es crucial registrar el error Y relanzarlo.
            // Si no se relanza, Spring lo considera un @Async exitoso y no se registrará el fallo.
            log.error("[EMBEDDING] Error fatal al generar embedding para idCvEmp={}: {}", idCvEmp, e.getMessage(), e);
            throw new CurriculumEmpleadoEmbeddingException(e.getMessage());
        }
    }
}
