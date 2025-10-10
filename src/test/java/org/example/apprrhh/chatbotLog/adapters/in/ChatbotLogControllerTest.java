package org.example.apprrhh.chatbotLog.adapters.in;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.apprrhh.chatbotLog.application.ChatbotLogService;
import org.example.apprrhh.chatbotLog.application.dto.ChatbotLogDTO;
import org.example.apprrhh.chatbotLog.application.dto.ChatbotLogRequest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ChatbotLogController.class)
@WithMockUser(authorities = {"ROLE_USER"})
class ChatbotLogControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ChatbotLogService service;
    @MockBean
    private org.example.apprrhh.LogSistema.application.LogSistemaService logSistemaService;

    @MockBean
    private org.example.apprrhh.notificacion.infrastructure.AlertingService alertingService;
    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void testCrear() throws Exception {
        ChatbotLogRequest request = new ChatbotLogRequest(1L, "¿Cómo solicitar vacaciones?", "Para solicitar vacaciones...", "Manual RRHH");
        ChatbotLogDTO response = new ChatbotLogDTO(1L, 1L, "¿Cómo solicitar vacaciones?", "Para solicitar vacaciones...", "Manual RRHH", LocalDateTime.now());

        when(service.crear(any(ChatbotLogRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/chatbot-log")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idChat").value(1L))
                .andExpect(jsonPath("$.idUsuario").value(1L))
                .andExpect(jsonPath("$.pregunta").value("¿Cómo solicitar vacaciones?"));
    }

    @Test
    void testListar() throws Exception {
        List<ChatbotLogDTO> logs = Arrays.asList(
                new ChatbotLogDTO(1L, 1L, "¿Cómo solicitar vacaciones?", "Para solicitar...", "Manual RRHH", LocalDateTime.now()),
                new ChatbotLogDTO(2L, 2L, "¿Cuál es el horario?", "El horario es...", "Reglamento", LocalDateTime.now())
        );
        Page<ChatbotLogDTO> page = new PageImpl<>(logs);

        when(service.listar(any(PageRequest.class))).thenReturn(page);

        mockMvc.perform(get("/api/chatbot-log")
                .param("page", "0")
                .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content[0].idChat").value(1L));
    }

    @Test
    void testObtenerPorId() throws Exception {
        ChatbotLogDTO response = new ChatbotLogDTO(1L, 1L, "¿Cómo solicitar vacaciones?", "Para solicitar...", "Manual RRHH", LocalDateTime.now());

        when(service.obtenerPorId(1L)).thenReturn(response);

        mockMvc.perform(get("/api/chatbot-log/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idChat").value(1L))
                .andExpect(jsonPath("$.pregunta").value("¿Cómo solicitar vacaciones?"));
    }

    @Test
    void testActualizar() throws Exception {
        ChatbotLogRequest request = new ChatbotLogRequest(1L, "Pregunta actualizada", "Respuesta actualizada", "Fuente actualizada");
        ChatbotLogDTO response = new ChatbotLogDTO(1L, 1L, "Pregunta actualizada", "Respuesta actualizada", "Fuente actualizada", LocalDateTime.now());

        when(service.actualizar(eq(1L), any(ChatbotLogRequest.class))).thenReturn(response);

        mockMvc.perform(put("/api/chatbot-log/1")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.pregunta").value("Pregunta actualizada"));
    }

    @Test
    void testEliminar() throws Exception {
        mockMvc.perform(delete("/api/chatbot-log/1")
                .with(csrf()))
                .andExpect(status().isOk());
    }

    @Test
    void testFiltrarPorUsuario() throws Exception {
        List<ChatbotLogDTO> logs = Arrays.asList(
                new ChatbotLogDTO(1L, 1L, "Pregunta usuario 1", "Respuesta", "Fuente", LocalDateTime.now())
        );
        Page<ChatbotLogDTO> page = new PageImpl<>(logs);

        when(service.filtrarPorUsuario(eq(1L), any(PageRequest.class))).thenReturn(page);

        mockMvc.perform(get("/api/chatbot-log/usuario/1")
                .param("page", "0")
                .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].idUsuario").value(1L));
    }

    @Test
    void testFiltrarPorFechas() throws Exception {
        List<ChatbotLogDTO> logs = Arrays.asList(
                new ChatbotLogDTO(1L, 1L, "Pregunta", "Respuesta", "Fuente", LocalDateTime.now())
        );
        Page<ChatbotLogDTO> page = new PageImpl<>(logs);

        when(service.filtrarPorFechas(any(LocalDateTime.class), any(LocalDateTime.class), any(PageRequest.class))).thenReturn(page);

        mockMvc.perform(get("/api/chatbot-log/fecha")
                .param("inicio", "2024-01-01T00:00:00")
                .param("fin", "2024-12-31T23:59:59")
                .param("page", "0")
                .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray());
    }

    @Test
    void testBuscarPorPregunta() throws Exception {
        List<ChatbotLogDTO> logs = Arrays.asList(
                new ChatbotLogDTO(1L, 1L, "¿Cómo solicitar vacaciones?", "Respuesta", "Fuente", LocalDateTime.now())
        );
        Page<ChatbotLogDTO> page = new PageImpl<>(logs);

        when(service.buscarPorPregunta(eq("vacaciones"), any(PageRequest.class))).thenReturn(page);

        mockMvc.perform(get("/api/chatbot-log/buscar")
                .param("keyword", "vacaciones")
                .param("page", "0")
                .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray());
    }

    @Test
    void testTopUsuarios() throws Exception {
        List<Object[]> topUsuarios = Arrays.asList(
                new Object[]{"Usuario 1", 10L},
                new Object[]{"Usuario 2", 8L}
        );

        when(service.topUsuariosActivos()).thenReturn(topUsuarios);

        mockMvc.perform(get("/api/chatbot-log/reportes/top-usuarios"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }
}
