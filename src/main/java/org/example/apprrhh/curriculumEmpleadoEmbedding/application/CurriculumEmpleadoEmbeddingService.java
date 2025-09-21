package org.example.apprrhh.curriculumEmpleadoEmbedding.application;

import lombok.RequiredArgsConstructor;
import org.example.apprrhh.curriculumEmpleado.domain.CurriculumEmpleadoRepository;
import org.example.apprrhh.curriculumEmpleadoEmbedding.domain.CurriculumEmpleadoEmbedding;
import org.example.apprrhh.curriculumEmpleadoEmbedding.domain.CurriculumEmpleadoEmbeddingRepository;
import org.example.apprrhh.curriculumEmpleadoEmbedding.infrastructure.CurriculumEmpleadoEmbeddingException;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.concurrent.ThreadLocalRandom;

@Service
@RequiredArgsConstructor
public class CurriculumEmpleadoEmbeddingService {
    private static final Logger log = LoggerFactory.getLogger(CurriculumEmpleadoEmbeddingService.class);

    private final CurriculumEmpleadoEmbeddingRepository repository;
    private final CurriculumEmpleadoRepository cvRepository;

    @Async
    public void generarEmbeddingAsync(Long idCvEmp, String modelo) {
        log.info("[EMBEDDING] Iniciando generación de embedding para idCvEmp={}, modelo={}", idCvEmp, modelo);
        var cv = cvRepository.findById(idCvEmp)
                .orElseThrow(() -> new CurriculumEmpleadoEmbeddingException("CV empleado no encontrado"));
        String modelName = (modelo != null && !modelo.isBlank()) ? modelo : "default-model";

        var existingOpt = repository.findByCurriculumEmpleadoIdAndModelo(idCvEmp, modelName);
        if (existingOpt.isPresent()) {
            var existing = existingOpt.get();
            if (cv.getHashSha256().equals(existing.getCvHashSha256())) {
                log.info("[EMBEDDING] No hay cambios en el CV, no se regenera embedding");
                return;
            }
            log.info("[EMBEDDING] Eliminando embedding previo id={}", existing.getIdCurriculumEmpleadoEmbedding());
            repository.deleteById(existing.getIdCurriculumEmpleadoEmbedding());
        }
        float[] vector = new float[768];
        ThreadLocalRandom rnd = ThreadLocalRandom.current();
        for (int i = 0; i < vector.length; i++) vector[i] = rnd.nextFloat();

        CurriculumEmpleadoEmbedding emb = CurriculumEmpleadoEmbedding.builder()
                .curriculumEmpleado(cv)
                .modelo(modelName)
                .dim(vector.length)
                .vector(vector)
                .cvHashSha256(cv.getHashSha256())
                .build();
        try {
            repository.save(emb);
            log.info("[EMBEDDING] Embedding guardado correctamente para idCvEmp={}, modelo={}", idCvEmp, modelName);
            // Verificación directa
            var verificado = repository.findByCurriculumEmpleadoIdAndModelo(idCvEmp, modelName);
            if (verificado.isPresent()) {
                log.info("[EMBEDDING] Verificación: embedding existe en la base de datos para idCvEmp={}, modelo={}", idCvEmp, modelName);
            } else {
                log.error("[EMBEDDING] Verificación: embedding NO existe en la base de datos para idCvEmp={}, modelo={}", idCvEmp, modelName);
            }
        } catch (Exception e) {
            log.error("[EMBEDDING] Error al guardar embedding: {}", e.getMessage(), e);
        }
    }

    @Async
    public void regenerarEmbeddings(Long idCvEmp, String modelo) {
        var cv = cvRepository.findById(idCvEmp)
                .orElseThrow(() -> new CurriculumEmpleadoEmbeddingException("CV empleado no encontrado"));
        String currentHash = cv.getHashSha256();
        if (modelo != null && !modelo.isBlank()) {
            repository.findByCurriculumEmpleadoIdAndModelo(idCvEmp, modelo).ifPresentOrElse(existing -> {
                if (!currentHash.equals(existing.getCvHashSha256())) {
                    repository.deleteById(existing.getIdCurriculumEmpleadoEmbedding());
                    generarEmbeddingAsync(idCvEmp, modelo);
                }
            }, () -> generarEmbeddingAsync(idCvEmp, modelo));
            return;
        }
        var lista = repository.findByCurriculumEmpleadoId(idCvEmp);
        if (lista.isEmpty()) {
            generarEmbeddingAsync(idCvEmp, null);
            return;
        }
        lista.forEach(existing -> {
            if (!currentHash.equals(existing.getCvHashSha256())) {
                repository.deleteById(existing.getIdCurriculumEmpleadoEmbedding());
                generarEmbeddingAsync(idCvEmp, existing.getModelo());
            }
        });
    }

    public void eliminarEmbeddingsPorCv(Long idCvEmp) {
        repository.deleteByCurriculumEmpleadoId(idCvEmp);
    }
}

