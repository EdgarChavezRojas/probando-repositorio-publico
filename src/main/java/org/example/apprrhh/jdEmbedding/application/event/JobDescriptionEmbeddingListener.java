package org.example.apprrhh.jdEmbedding.application.event;

import lombok.RequiredArgsConstructor;
import org.example.apprrhh.jdEmbedding.application.JobDescriptionEmbeddingService;
import org.example.apprrhh.jobDescription.application.event.JobDescriptionCreadaEvent;
import org.springframework.scheduling.annotation.Async;
import org.springframework.transaction.event.TransactionalEventListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;

@Component
@RequiredArgsConstructor
public class JobDescriptionEmbeddingListener {
    private final JobDescriptionEmbeddingService embeddingService;
    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onJobDescriptionCreada(JobDescriptionCreadaEvent event) {
        embeddingService.generarEmbeddingAsync(event.idJobDescription(), event.modelo());
    }
}

