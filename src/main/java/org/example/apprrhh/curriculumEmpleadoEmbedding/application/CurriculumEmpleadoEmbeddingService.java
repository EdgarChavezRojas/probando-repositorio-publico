package org.example.apprrhh.curriculumEmpleadoEmbedding.application;

import lombok.RequiredArgsConstructor;
import org.example.apprrhh.curriculumEmpleado.domain.CurriculumEmpleadoRepository;
import org.example.apprrhh.curriculumEmpleadoEmbedding.domain.CurriculumEmpleadoEmbeddingRepository;
import org.example.apprrhh.curriculumEmpleadoEmbedding.infrastructure.CurriculumEmpleadoEmbeddingException;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional // Por defecto, el servicio es de solo lectura
public class CurriculumEmpleadoEmbeddingService {
    private static final Logger log = LoggerFactory.getLogger(CurriculumEmpleadoEmbeddingService.class);

    private final CurriculumEmpleadoEmbeddingRepository repository;
    private final CurriculumEmpleadoRepository cvRepository;

    // ¡La inyección limpia!
    private final CurriculumEmpleadoEmbeddingGenerator generator;

    /**
     * Lanza la regeneración de embeddings.
     * Este método es @Async para liberar al hilo que lo llama (ej. un Controller).
     * Luego, delega el trabajo real de CADA embedding al Generator,
     * que también es @Async (creando un patrón fan-out).
     */
    @Async
    public void regenerarEmbeddings(Long idCvEmp, String modelo) {
        log.info("[ORQUESTADOR] Recibida solicitud de regeneración para idCvEmp={}, modelo={}", idCvEmp, modelo);
        var cv = cvRepository.findById(idCvEmp)
                .orElseThrow(() -> new CurriculumEmpleadoEmbeddingException("CV empleado no encontrado"));
        String currentHash = cv.getHashSha256();

        // Ya no se necesita AopContext.currentProxy()

        if (modelo != null && !modelo.isBlank()) {
            // Caso 1: Modelo específico
            repository.findByCurriculumEmpleadoIdAndModelo(idCvEmp, modelo).ifPresentOrElse(existing -> {
                if (!currentHash.equals(existing.getCvHashSha256())) {
                    // El hash cambió, se lanza la tarea de regeneración.
                    // No es necesario borrar aquí, el generator lo hará atómicamente.
                    generator.generarEmbeddingAsync(idCvEmp, modelo);
                } else {
                    log.info("[ORQUESTADOR] Hash actual para modelo {}. No se regenera.", modelo);
                }
            }, () -> {
                // No existe, se lanza la tarea de generación.
                log.info("[ORQUESTADOR] No existe embedding para modelo {}. Lanzando generación.", modelo);
                generator.generarEmbeddingAsync(idCvEmp, modelo);
            });
            return;
        }

        // Caso 2: Sin modelo (todos los embeddings del CV)
        var lista = repository.findByCurriculumEmpleadoId(idCvEmp);
        if (lista.isEmpty()) {
            log.info("[ORQUESTADOR] No existen embeddings. Lanzando generación default.");
            generator.generarEmbeddingAsync(idCvEmp, null); // Genera el default
            return;
        }

        log.info("[ORQUESTADOR] Revisando {} embeddings existentes para idCvEmp={}", lista.size(), idCvEmp);
        lista.forEach(existing -> {
            if (!currentHash.equals(existing.getCvHashSha256())) {
                // El hash cambió, lanzar una tarea asíncrona por cada uno.
                log.info("[ORQUESTADOR] Hash obsoleto para modelo {}. Lanzando regeneración.", existing.getModelo());
                generator.generarEmbeddingAsync(idCvEmp, existing.getModelo());
            }
        });
    }

    @Transactional // Sobrescribe el readOnly = true de la clase
    public void eliminarEmbeddingsPorCv(Long idCvEmp) {
        log.info("Eliminando todos los embeddings para idCvEmp={}", idCvEmp);
        repository.deleteByCurriculumEmpleadoId(idCvEmp);
    }
}