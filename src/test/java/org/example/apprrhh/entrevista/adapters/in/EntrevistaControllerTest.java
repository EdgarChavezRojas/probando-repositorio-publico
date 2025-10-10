package org.example.apprrhh.entrevista.adapters.in;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.apprrhh.entrevista.application.EntrevistaService;
import org.example.apprrhh.entrevista.application.dto.EntrevistaDTO;
import org.example.apprrhh.entrevista.application.dto.EntrevistaRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(EntrevistaController.class)
class EntrevistaControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private EntrevistaService service;
    @MockBean
    private org.example.apprrhh.LogSistema.application.LogSistemaService logSistemaService;

    @MockBean
    private org.example.apprrhh.notificacion.infrastructure.AlertingService alertingService;
    @Autowired
    private ObjectMapper objectMapper;

    private EntrevistaRequest entrevistaRequest;
    private EntrevistaDTO entrevistaDTO;

    @BeforeEach
    void setUp() {
        entrevistaRequest = new EntrevistaRequest(
                1L,
                LocalDateTime.of(2024, 1, 15, 10, 0, 0),
                "Juan Pérez",
                85,
                "Buen candidato, conocimientos sólidos"
        );

        entrevistaDTO = new EntrevistaDTO(
                1L,
                1L,
                LocalDateTime.of(2024, 1, 15, 10, 0, 0),
                "Juan Pérez",
                85,
                "Buen candidato, conocimientos sólidos"
        );
    }

    @Test
    @WithMockUser(roles = "USER")
    void testCrear() throws Exception {
        when(service.crear(any(EntrevistaRequest.class))).thenReturn(entrevistaDTO);

        mockMvc.perform(post("/api/entrevista")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(entrevistaRequest)))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.idEntrevista").value(1L))
                .andExpect(jsonPath("$.idProceso").value(1L))
                .andExpect(jsonPath("$.entrevistador").value("Juan Pérez"))
                .andExpect(jsonPath("$.puntaje").value(85))
                .andExpect(jsonPath("$.comentarios").value("Buen candidato, conocimientos sólidos"));

        verify(service).crear(any(EntrevistaRequest.class));
    }

    @Test
    @WithMockUser(roles = "USER")
    void testObtener() throws Exception {
        when(service.obtener(1L)).thenReturn(entrevistaDTO);

        mockMvc.perform(get("/api/entrevista/1")
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.idEntrevista").value(1L))
                .andExpect(jsonPath("$.idProceso").value(1L))
                .andExpect(jsonPath("$.entrevistador").value("Juan Pérez"))
                .andExpect(jsonPath("$.puntaje").value(85))
                .andExpect(jsonPath("$.comentarios").value("Buen candidato, conocimientos sólidos"));

        verify(service).obtener(1L);
    }

    @Test
    @WithMockUser(roles = "USER")
    void testListar() throws Exception {
        Pageable pageable = PageRequest.of(0, 10);
        Page<EntrevistaDTO> page = new PageImpl<>(List.of(entrevistaDTO), pageable, 1);

        when(service.listar(any(Pageable.class))).thenReturn(page);

        mockMvc.perform(get("/api/entrevista")
                        .with(csrf())
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content[0].idEntrevista").value(1L))
                .andExpect(jsonPath("$.content[0].entrevistador").value("Juan Pérez"))
                .andExpect(jsonPath("$.totalElements").value(1));

        verify(service).listar(any(Pageable.class));
    }

    @Test
    @WithMockUser(roles = "USER")
    void testEliminar() throws Exception {
        doNothing().when(service).eliminar(1L);

        mockMvc.perform(delete("/api/entrevista/1")
                        .with(csrf()))
                .andExpect(status().isNoContent());

        verify(service).eliminar(1L);
    }

    @Test
    @WithMockUser(roles = "USER")
    void testListarPorProceso() throws Exception {
        Pageable pageable = PageRequest.of(0, 10);
        Page<EntrevistaDTO> page = new PageImpl<>(List.of(entrevistaDTO), pageable, 1);

        when(service.listarPorProceso(eq(1L), any(Pageable.class))).thenReturn(page);

        mockMvc.perform(get("/api/entrevista/proceso/1")
                        .with(csrf())
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content[0].idProceso").value(1L))
                .andExpect(jsonPath("$.totalElements").value(1));

        verify(service).listarPorProceso(eq(1L), any(Pageable.class));
    }

    @Test
    @WithMockUser(roles = "USER")
    void testActualizar() throws Exception {
        when(service.actualizar(eq(1L), any(EntrevistaRequest.class))).thenReturn(entrevistaDTO);

        mockMvc.perform(put("/api/entrevista/1")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(entrevistaRequest)))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.idEntrevista").value(1L))
                .andExpect(jsonPath("$.entrevistador").value("Juan Pérez"))
                .andExpect(jsonPath("$.puntaje").value(85));

        verify(service).actualizar(eq(1L), any(EntrevistaRequest.class));
    }
}
