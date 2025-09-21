package org.example.apprrhh.chatbotLog.domain;

import org.example.apprrhh.chatbotLog.application.dto.AlertaPreguntaDTO;
import org.example.apprrhh.chatbotLog.application.dto.ConteoTemporalDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface ChatbotLogRepository {
    ChatbotLog save(ChatbotLog log);
    Optional<ChatbotLog> findById(Long id);
    void deleteById(Long id);
    Page<ChatbotLog> findAll(Pageable pageable);

    Page<ChatbotLog> findByUsuario(Long idUsuario, Pageable pageable);
    Page<ChatbotLog> findByRangoFechas(LocalDateTime inicio, LocalDateTime fin, Pageable pageable);
    Page<ChatbotLog> buscarPorPregunta(String keyword, Pageable pageable);

    List<Object[]> topUsuariosActivos();
    List<Object[]> preguntasFrecuentes();
    List<ConteoTemporalDTO> conteoPorDia();
    List<AlertaPreguntaDTO> detectarPreguntasRecurrentes(
             LocalDateTime desde,
             LocalDateTime hasta,
             Long umbral
    );
}
