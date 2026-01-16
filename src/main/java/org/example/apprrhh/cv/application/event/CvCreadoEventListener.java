package org.example.apprrhh.cv.application.event;

import lombok.RequiredArgsConstructor;
import org.example.apprrhh.cvEmbedding.application.CvEmbeddingGenerator;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;
import org.springframework.transaction.event.TransactionPhase;

@Component
@RequiredArgsConstructor
public class CvCreadoEventListener {
    private final CvEmbeddingGenerator embeddingGenerator;

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleCvCreadoEvent(CvCreadoEvent event) {
        embeddingGenerator.generarEmbeddingAsync(event.getIdCv(), event.getModelo());
    }
}
