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
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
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
    private ChatbotLogService self; // Proxy para llamadas transaccionales internas

    private static final String NO_EXISTE_LOG = "No existe log con ID %d";
    private static final String PREGUNTA_VACIA = "La pregunta no puede estar vacía";
    private static final String RESPUESTA_VACIA = "La respuesta no puede estar vacía";

    @Autowired
    private void setSelf(@Lazy ChatbotLogService self) {
        this.self = self;
    }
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
                .orElseThrow(() -> new ChatbotLogException(String.format(NO_EXISTE_LOG, id)));
    }


    @Transactional
    public ChatbotLogDTO actualizar(Long id, ChatbotLogRequest request) {
        validar(request);
        ChatbotLog existente = repository.findById(id)
                .orElseThrow(() -> new ChatbotLogException(String.format(NO_EXISTE_LOG, id)));
        existente.setPregunta(request.pregunta());
        existente.setRespuesta(request.respuesta());
        existente.setFuentesCitadas(request.fuentesCitadas());
        return mapper.toDTO(repository.save(existente));
    }


    @Transactional
    public void eliminar(Long id) {
        if (repository.findById(id).isEmpty()) {
            throw new ChatbotLogException(String.format(NO_EXISTE_LOG, id));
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
        // Usar el proxy inyectado en vez de this.listar(pageable)
        Page<ChatbotLogDTO> logs = self.listar(pageable);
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
            throw new ChatbotLogException(PREGUNTA_VACIA);
        }
        if (request.respuesta() == null || request.respuesta().isBlank()) {
            throw new ChatbotLogException(RESPUESTA_VACIA);
        }
    }
}