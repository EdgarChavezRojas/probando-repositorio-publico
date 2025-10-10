package org.example.apprrhh.candidato.adapters.in;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.apprrhh.candidato.application.CandidatoService;
import org.example.apprrhh.candidato.application.dto.CandidatoDTO;
import org.example.apprrhh.candidato.application.dto.CandidatoRequest;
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

import java.util.Collections;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(CandidatoController.class)
@WithMockUser(roles = "USER")
class CandidatoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private CandidatoService service;

    @Autowired
    private ObjectMapper objectMapper;
    @MockBean
    private org.example.apprrhh.LogSistema.application.LogSistemaService logSistemaService;

    @MockBean
    private org.example.apprrhh.notificacion.infrastructure.AlertingService alertingService;
    private CandidatoDTO candidatoDTO;
    private CandidatoRequest candidatoRequest;

    @BeforeEach
    void setUp() {
        candidatoDTO = new CandidatoDTO(
                1L,
                "Juan",
                "Pérez",
                "juan.perez@email.com",
                "1234567890",
                "LinkedIn"
        );

        candidatoRequest = new CandidatoRequest(
                "Juan",
                "Pérez",
                "juan.perez@email.com",
                "1234567890",
                "LinkedIn"
        );
    }

    @Test
    void crear_DeberiaCrearCandidato() throws Exception {
        when(service.create(any(CandidatoRequest.class))).thenReturn(candidatoDTO);

        mockMvc.perform(post("/api/candidato")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(candidatoRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.idCandidato").value(1L))
                .andExpect(jsonPath("$.nombre").value("Juan"))
                .andExpect(jsonPath("$.apellido").value("Pérez"))
                .andExpect(jsonPath("$.email").value("juan.perez@email.com"));

        verify(service).create(any(CandidatoRequest.class));
    }

    @Test
    void obtenerPorId_DeberiaRetornarCandidato() throws Exception {
        when(service.findById(1L)).thenReturn(Optional.of(candidatoDTO));

        mockMvc.perform(get("/api/candidato/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idCandidato").value(1L))
                .andExpect(jsonPath("$.nombre").value("Juan"));

        verify(service).findById(1L);
    }

    @Test
    void obtenerPorId_DeberiaRetornar404CuandoNoExiste() throws Exception {
        when(service.findById(1L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/candidato/1"))
                .andExpect(status().isNotFound());

        verify(service).findById(1L);
    }

    @Test
    void listar_DeberiaRetornarCandidatosPaginados() throws Exception {
        Page<CandidatoDTO> page = new PageImpl<>(Collections.singletonList(candidatoDTO));
        when(service.findAll(any(Pageable.class))).thenReturn(page);

        mockMvc.perform(get("/api/candidato")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].idCandidato").value(1L));

        verify(service).findAll(any(Pageable.class));
    }


    @Test
    void actualizar_DeberiaActualizarCandidato() throws Exception {
        when(service.update(eq(1L), any(CandidatoRequest.class))).thenReturn(Optional.ofNullable(candidatoDTO));

        mockMvc.perform(put("/api/candidato/1")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(candidatoRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idCandidato").value(1L));

        verify(service).update(eq(1L), any(CandidatoRequest.class));
    }

    @Test
    void eliminar_DeberiaEliminarCandidato() throws Exception {
        doNothing().when(service).deleteById(1L);

        mockMvc.perform(delete("/api/candidato/1")
                        .with(csrf()))
                .andExpect(status().isNoContent());

        verify(service).deleteById(1L);
    }


}
