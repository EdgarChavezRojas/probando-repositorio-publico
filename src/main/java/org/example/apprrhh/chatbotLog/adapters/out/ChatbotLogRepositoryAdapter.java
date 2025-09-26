package org.example.apprrhh.chatbotLog.adapters.out;

import lombok.RequiredArgsConstructor;
import org.example.apprrhh.chatbotLog.application.dto.AlertaPreguntaDTO;
import org.example.apprrhh.chatbotLog.application.dto.ConteoTemporalView;
import org.example.apprrhh.chatbotLog.domain.ChatbotLog;
import org.example.apprrhh.chatbotLog.domain.ChatbotLogRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class ChatbotLogRepositoryAdapter implements ChatbotLogRepository {

    private final ChatbotLogJpaRepository jpaRepository;

    @Override
    public ChatbotLog save(ChatbotLog entity) {
        return jpaRepository.save(entity);
    }

    @Override
    public Optional<ChatbotLog> findById(Long id) {
        return jpaRepository.findById(id);
    }

    @Override
    public void deleteById(Long id) {
        jpaRepository.deleteById(id);
    }

    @Override
    public Page<ChatbotLog> findAll(Pageable pageable) {
        return jpaRepository.findAll(pageable);
    }

    @Override
    public Page<ChatbotLog> findByUsuario(Long idUsuario, Pageable pageable) {
        return jpaRepository.findByUsuario_IdUsuario(idUsuario, pageable);
    }

    @Override
    public Page<ChatbotLog> findByRangoFechas(LocalDateTime inicio, LocalDateTime fin, Pageable pageable) {
        return jpaRepository.findByTsBetween(inicio, fin, pageable);
    }

    @Override
    public Page<ChatbotLog> buscarPorPregunta(String keyword, Pageable pageable) {
        return jpaRepository.findByPreguntaContainingIgnoreCase(keyword, pageable);
    }

    @Override
    public List<Object[]> topUsuariosActivos() {
        return jpaRepository.usuariosMasActivos();
    }

    @Override
    public List<Object[]> preguntasFrecuentes() {
        return jpaRepository.obtenerPreguntasFrecuentes();
    }

    @Override
    public List<ConteoTemporalView> conteoPorDia() {
        return jpaRepository.conteoPorDia();
    }

    @Override
    public List<AlertaPreguntaDTO> detectarPreguntasRecurrentes(LocalDateTime desde, LocalDateTime hasta, Long umbral) {
        return jpaRepository.detectarPreguntasRecurrentes(desde, hasta, umbral);
    }


}