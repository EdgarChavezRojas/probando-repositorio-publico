package org.example.apprrhh.tipoDependiente.adapters.in;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.apprrhh.tipoDependiente.application.TipoDependienteService;
import org.example.apprrhh.tipoDependiente.application.dto.TipoDependienteDTO;
import org.example.apprrhh.tipoDependiente.application.dto.TipoDependienteRequest;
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

@WebMvcTest(TipoDependienteController.class)
@WithMockUser(username = "admin", roles = {"ADMIN"})
class TipoDependienteControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private TipoDependienteService service;
    @MockBean
    private org.example.apprrhh.LogSistema.application.LogSistemaService logSistemaService;
    @MockBean
    private org.example.apprrhh.notificacion.infrastructure.AlertingService alertingService;
    @Autowired
    private ObjectMapper objectMapper;

    private TipoDependienteDTO tipoDependienteDTO;
    private TipoDependienteRequest tipoDependienteRequest;
    private Page<TipoDependienteDTO> tipoDependientePage;

    @BeforeEach
    void setUp() {
        tipoDependienteDTO = new TipoDependienteDTO(
                1L, "Hijo", "Hijo dependiente menor de edad"
        );

        tipoDependienteRequest = new TipoDependienteRequest(
                "Hijo", "Hijo dependiente menor de edad"
        );

        tipoDependientePage = new PageImpl<>(Arrays.asList(tipoDependienteDTO));
    }

    @Test
    void testCreate() throws Exception {
        when(service.create(any(TipoDependienteRequest.class))).thenReturn(tipoDependienteDTO);

        mockMvc.perform(post("/api/tipo-dependientes")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(tipoDependienteRequest)))
                .andExpect(status().isCreated())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.idTipoDep").value(1))
                .andExpect(jsonPath("$.nombre").value("Hijo"))
                .andExpect(jsonPath("$.descripcion").value("Hijo dependiente menor de edad"));

        verify(service).create(any(TipoDependienteRequest.class));
    }

    @Test
    void testUpdate() throws Exception {
        when(service.update(eq(1L), any(TipoDependienteRequest.class))).thenReturn(tipoDependienteDTO);

        mockMvc.perform(put("/api/tipo-dependientes/1")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(tipoDependienteRequest)))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.idTipoDep").value(1))
                .andExpect(jsonPath("$.nombre").value("Hijo"));

        verify(service).update(eq(1L), any(TipoDependienteRequest.class));
    }

    @Test
    void testListAll() throws Exception {
        when(service.listAll(any(Pageable.class))).thenReturn(tipoDependientePage);

        mockMvc.perform(get("/api/tipo-dependientes")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.content[0].idTipoDep").value(1))
                .andExpect(jsonPath("$.content[0].nombre").value("Hijo"));

        verify(service).listAll(any(Pageable.class));
    }

    @Test
    void testDelete() throws Exception {
        doNothing().when(service).delete(1L);

        mockMvc.perform(delete("/api/tipo-dependientes/1")
                        .with(csrf()))
                .andExpect(status().isNoContent());

        verify(service).delete(1L);
    }
}
