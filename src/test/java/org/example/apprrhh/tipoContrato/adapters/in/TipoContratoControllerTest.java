package org.example.apprrhh.tipoContrato.adapters.in;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.apprrhh.tipoContrato.application.TipoContratoService;
import org.example.apprrhh.tipoContrato.application.dto.TipoContratoDTO;
import org.example.apprrhh.tipoContrato.application.dto.TipoContratoRequest;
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
import java.util.Optional;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(TipoContratoController.class)
@WithMockUser(username = "admin", roles = {"ADMIN"})
class TipoContratoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private TipoContratoService tipoContratoService;
    @MockBean
    private org.example.apprrhh.LogSistema.application.LogSistemaService logSistemaService;
    @MockBean
    private org.example.apprrhh.notificacion.infrastructure.AlertingService alertingService;
    @Autowired
    private ObjectMapper objectMapper;

    private TipoContratoDTO tipoContratoDTO;
    private TipoContratoRequest tipoContratoRequest;
    private Page<TipoContratoDTO> tipoContratoPage;

    @BeforeEach
    void setUp() {
        tipoContratoDTO = new TipoContratoDTO(
                1L, "Tiempo Completo", "Contrato por tiempo completo", "Régimen General", 12
        );

        tipoContratoRequest = new TipoContratoRequest(
                "Tiempo Completo", "Contrato por tiempo completo", "Régimen General", 12
        );

        tipoContratoPage = new PageImpl<>(Arrays.asList(tipoContratoDTO));
    }

    @Test
    void testGetAll() throws Exception {
        when(tipoContratoService.findAll(any(Pageable.class))).thenReturn(tipoContratoPage);

        mockMvc.perform(get("/api/tipo-contrato")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.content[0].idTipoContrato").value(1))
                .andExpect(jsonPath("$.content[0].nombre").value("Tiempo Completo"))
                .andExpect(jsonPath("$.content[0].regimen").value("Régimen General"));

        verify(tipoContratoService).findAll(any(Pageable.class));
    }

    @Test
    void testGetById() throws Exception {
        when(tipoContratoService.findById(1L)).thenReturn(Optional.of(tipoContratoDTO));

        mockMvc.perform(get("/api/tipo-contrato/1"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.idTipoContrato").value(1))
                .andExpect(jsonPath("$.nombre").value("Tiempo Completo"))
                .andExpect(jsonPath("$.duracionMeses").value(12));

        verify(tipoContratoService).findById(1L);
    }

    @Test
    void testGetByIdNotFound() throws Exception {
        when(tipoContratoService.findById(1L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/tipo-contrato/1"))
                .andExpect(status().isNotFound());

        verify(tipoContratoService).findById(1L);
    }

    @Test
    void testCreate() throws Exception {
        when(tipoContratoService.create(any(TipoContratoRequest.class))).thenReturn(tipoContratoDTO);

        mockMvc.perform(post("/api/tipo-contrato")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(tipoContratoRequest)))
                .andExpect(status().isCreated())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.idTipoContrato").value(1))
                .andExpect(jsonPath("$.nombre").value("Tiempo Completo"));

        verify(tipoContratoService).create(any(TipoContratoRequest.class));
    }

    @Test
    void testUpdate() throws Exception {
        when(tipoContratoService.update(eq(1L), any(TipoContratoRequest.class))).thenReturn(Optional.of(tipoContratoDTO));

        mockMvc.perform(put("/api/tipo-contrato/1")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(tipoContratoRequest)))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.idTipoContrato").value(1));

        verify(tipoContratoService).update(eq(1L), any(TipoContratoRequest.class));
    }

    @Test
    void testUpdateNotFound() throws Exception {
        when(tipoContratoService.update(eq(1L), any(TipoContratoRequest.class))).thenReturn(Optional.empty());

        mockMvc.perform(put("/api/tipo-contrato/1")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(tipoContratoRequest)))
                .andExpect(status().isNotFound());

        verify(tipoContratoService).update(eq(1L), any(TipoContratoRequest.class));
    }

    @Test
    void testDelete() throws Exception {
        doNothing().when(tipoContratoService).deleteById(1L);

        mockMvc.perform(delete("/api/tipo-contrato/1")
                        .with(csrf()))
                .andExpect(status().isNoContent());

        verify(tipoContratoService).deleteById(1L);
    }
}
