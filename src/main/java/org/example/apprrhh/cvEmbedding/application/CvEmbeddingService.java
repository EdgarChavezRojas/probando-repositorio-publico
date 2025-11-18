package org.example.apprrhh.cvEmbedding.application;

import lombok.RequiredArgsConstructor;
import org.example.apprrhh.cv.domain.CvRepository;
import org.example.apprrhh.cvEmbedding.domain.CvEmbeddingRepository;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


@Service
@RequiredArgsConstructor
public class CvEmbeddingService {

    private final CvEmbeddingRepository repository;
    private final CvRepository cvRepository;
    private final CvEmbeddingGenerator generator;

    /**
     * Lanza la regeneración de embeddings para un CV.
     * Se ejecuta asíncronamente (para liberar al cliente que llama) pero
     * orquesta síncronamente las llamadas al generador.
     */
    @Async
    @Transactional // Esta transacción es solo para leer la lista de modelos
    public void regenerarEmbeddings(Long idCv, String modelo) {
        // Validar que el CV existe antes de lanzar tareas.
        if (!cvRepository.existsById(idCv)) {
            throw new IllegalArgumentException("CV no encontrado: %d".formatted(idCv));
        }

        if (modelo != null && !modelo.isBlank()) {
            // Caso 1: Regenerar para un modelo específico.
            // Simplemente llamamos al generador. Él se encarga de la lógica
            // de hash, borrado y creación en su propia transacción @Async.
            generator.generarEmbeddingAsync(idCv, modelo);
            return;
        }

        // Caso 2: Regenerar para todos los modelos existentes (o el default).
        var existentes = repository.findByCvId(idCv);
        if (existentes.isEmpty()) {
            // Si no tiene embeddings, crear el default.
            generator.generarEmbeddingAsync(idCv, null);
            return;
        }

        // Para cada modelo que ya tenía, lanzar una regeneración.
        // El generador comprobará el hash en cada llamada.
        existentes.forEach(e -> generator.generarEmbeddingAsync(idCv, e.getModelo()));
    }

    /**
     * Elimina todos los embeddings asociados a un CV.
     * Esta es una operación síncrona y transaccional.
     */
    @Transactional // Sobrescribe el readOnly = true de la clase
    public void eliminarEmbeddingsPorCv(Long idCv) {
        repository.deleteByCvId(idCv);
    }
}