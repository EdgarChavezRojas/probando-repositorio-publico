package org.example.apprrhh.reglaAsistencia.adapters.in;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.apprrhh.reglaAsistencia.application.ReglaAsistenciaService;
import org.example.apprrhh.reglaAsistencia.application.dto.ReglaAsistenciaDTO;
import org.example.apprrhh.reglaAsistencia.application.dto.ReglaAsistenciaRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ReglaAsistenciaController.class)
@WithMockUser(username = "admin", roles = {"ADMIN"})
class ReglaAsistenciaControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ReglaAsistenciaService service;
    @MockBean
    private org.example.apprrhh.LogSistema.application.LogSistemaService logSistemaService;
    @MockBean
    private org.example.apprrhh.notificacion.infrastructure.AlertingService alertingService;
    @Autowired
    private ObjectMapper objectMapper;

    private ReglaAsistenciaDTO reglaDTO;
    private ReglaAsistenciaRequest reglaRequest;
    private Page<ReglaAsistenciaDTO> reglaPage;

    @BeforeEach
    void setUp() {
        reglaDTO = new ReglaAsistenciaDTO(
                1L, 15, "{\"formula\":\"tardia\"}", "{\"formula\":\"falta\"}", "{\"politica\":\"ausencia\"}"
        );

        reglaRequest = new ReglaAsistenciaRequest(
                15, "{\"formula\":\"tardia\"}", "{\"formula\":\"falta\"}", "{\"politica\":\"ausencia\"}"
        );

        reglaPage = new PageImpl<>(Arrays.asList(reglaDTO));
    }

    @Test
    void testCreate() throws Exception {
        when(service.create(any(ReglaAsistenciaRequest.class))).thenReturn(reglaDTO);

        mockMvc.perform(post("/api/reglas-asistencia")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(reglaRequest)))
                .andExpect(status().isCreated())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.idRegla").value(1))
                .andExpect(jsonPath("$.toleranciaMin").value(15))
                .andExpect(jsonPath("$.descTardiaFormulaJson").value("{\"formula\":\"tardia\"}"));

        verify(service).create(any(ReglaAsistenciaRequest.class));
    }

    @Test
    void testListAll() throws Exception {
        when(service.listAll(any(Pageable.class))).thenReturn(reglaPage);

        mockMvc.perform(get("/api/reglas-asistencia")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.content[0].idRegla").value(1))
                .andExpect(jsonPath("$.content[0].toleranciaMin").value(15));

        verify(service).listAll(any(Pageable.class));
    }

    @Test
    void testGet() throws Exception {
        when(service.findById(1L)).thenReturn(reglaDTO);

        mockMvc.perform(get("/api/reglas-asistencia/1"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.idRegla").value(1))
                .andExpect(jsonPath("$.toleranciaMin").value(15));

        verify(service).findById(1L);
    }

    @Test
    void testUpdate() throws Exception {
        when(service.update(eq(1L), any(ReglaAsistenciaRequest.class))).thenReturn(reglaDTO);

        mockMvc.perform(put("/api/reglas-asistencia/1")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(reglaRequest)))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.idRegla").value(1));

        verify(service).update(eq(1L), any(ReglaAsistenciaRequest.class));
    }

    @Test
    void testDelete() throws Exception {
        doNothing().when(service).delete(1L);

        mockMvc.perform(delete("/api/reglas-asistencia/1")
                        .with(csrf()))
                .andExpect(status().isNoContent());

        verify(service).delete(1L);
    }
}
