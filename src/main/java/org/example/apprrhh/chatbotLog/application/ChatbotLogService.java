package org.example.apprrhh.chatbotLog.application;

import lombok.RequiredArgsConstructor;
import org.example.apprrhh.chatbotLog.application.dto.AlertaPreguntaDTO;
import org.example.apprrhh.chatbotLog.application.dto.ChatbotLogDTO;
import org.example.apprrhh.chatbotLog.application.dto.ChatbotLogRequest;
import org.example.apprrhh.chatbotLog.application.dto.ConteoTemporalView;
import org.example.apprrhh.chatbotLog.application.mapper.ChatbotLogMapper;
import org.example.apprrhh.chatbotLog.domain.ChatbotLog;
import org.example.apprrhh.chatbotLog.domain.ChatbotLogRepository;
import org.example.apprrhh.chatbotLog.infrastructure.ChatbotLogException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ChatbotLogService {

    private final ChatbotLogRepository repository;
    private final ChatbotLogMapper mapper;


    @Transactional
    public ChatbotLogDTO crear(ChatbotLogRequest request) {
        validar(request);
        ChatbotLog entity = mapper.toEntity(request);
        return mapper.toDTO(repository.save(entity));
    }


    @Transactional(readOnly = true)
    public Page<ChatbotLogDTO> listar(Pageable pageable) {
        return repository.findAll(pageable).map(mapper::toDTO);
    }


    @Transactional(readOnly = true)
    public ChatbotLogDTO obtenerPorId(Long id) {
        return repository.findById(id)
                .map(mapper::toDTO)
                .orElseThrow(() -> new ChatbotLogException("No existe log con ID " + id));
    }


    @Transactional
    public ChatbotLogDTO actualizar(Long id, ChatbotLogRequest request) {
        validar(request);
        ChatbotLog existente = repository.findById(id)
                .orElseThrow(() -> new ChatbotLogException("No existe log con ID " + id));
        existente.setPregunta(request.pregunta());
        existente.setRespuesta(request.respuesta());
        existente.setFuentesCitadas(request.fuentesCitadas());
        return mapper.toDTO(repository.save(existente));
    }


    @Transactional
    public void eliminar(Long id) {
        if (repository.findById(id).isEmpty()) {
            throw new ChatbotLogException("No existe log con ID " + id);
        }
        repository.deleteById(id);
    }


    @Transactional(readOnly = true)
    public Page<ChatbotLogDTO> filtrarPorUsuario(Long idUsuario, Pageable pageable) {
        return repository.findByUsuario(idUsuario, pageable).map(mapper::toDTO);
    }

    @Transactional(readOnly = true)
    public Page<ChatbotLogDTO> filtrarPorFechas(LocalDateTime inicio, LocalDateTime fin, Pageable pageable) {
        return repository.findByRangoFechas(inicio, fin, pageable).map(mapper::toDTO);
    }

    @Transactional(readOnly = true)
    public Page<ChatbotLogDTO> buscarPorPregunta(String keyword, Pageable pageable) {
        return repository.buscarPorPregunta(keyword, pageable).map(mapper::toDTO);
    }


    @Transactional(readOnly = true)
    public List<Object[]> topUsuariosActivos() {
        return repository.topUsuariosActivos();
    }

    @Transactional(readOnly = true)
    public List<Object[]> preguntasFrecuentes() {
        return repository.preguntasFrecuentes();
    }


    @Transactional(readOnly = true)
    public String exportarCSV(Pageable pageable) {
        Page<ChatbotLogDTO> logs = listar(pageable);
        StringWriter sw = new StringWriter();
        PrintWriter pw = new PrintWriter(sw);
        pw.println("ID,Usuario,Pregunta,Respuesta,Fuentes,Fecha");
        logs.forEach(log -> pw.printf("%d,%s,%s,%s,%s,%s%n",
                log.idChat(),
                log.idUsuario(),
                log.pregunta().replace(",", " "),
                log.respuesta().replace(",", " "),
                log.fuentesCitadas(),
                log.ts()));
        return sw.toString();
    }
    @Transactional(readOnly = true)
    public List<AlertaPreguntaDTO> detectarPreguntasRecurrentes(LocalDateTime desde, LocalDateTime hasta, Long umbral) {
        return repository.detectarPreguntasRecurrentes(desde, hasta, umbral);
    }
    @Transactional(readOnly = true)
    public List<ConteoTemporalView> obtenerConteoPorDia() {
        return repository.conteoPorDia();
    }

    private void validar(ChatbotLogRequest request) {
        if (request.pregunta() == null || request.pregunta().isBlank()) {
            throw new ChatbotLogException("La pregunta no puede estar vacía");
        }
        if (request.respuesta() == null || request.respuesta().isBlank()) {
            throw new ChatbotLogException("La respuesta no puede estar vacía");
        }
    }
}