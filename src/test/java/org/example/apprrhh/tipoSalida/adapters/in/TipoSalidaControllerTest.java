package org.example.apprrhh.tipoSalida.adapters.in;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.apprrhh.tipoSalida.application.TipoSalidaService;
import org.example.apprrhh.tipoSalida.application.dto.TipoSalidaDTO;
import org.example.apprrhh.tipoSalida.application.dto.TipoSalidaRequest;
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

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(TipoSalidaController.class)
@WithMockUser(username = "admin", roles = {"ADMIN"})
class TipoSalidaControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private TipoSalidaService service;
    @MockBean
    private org.example.apprrhh.LogSistema.application.LogSistemaService logSistemaService;
    @MockBean
    private org.example.apprrhh.notificacion.infrastructure.AlertingService alertingService;
    @Autowired
    private ObjectMapper objectMapper;

    private TipoSalidaDTO tipoSalidaDTO;
    private TipoSalidaRequest tipoSalidaRequest;
    private Page<TipoSalidaDTO> tipoSalidaPage;

    @BeforeEach
    void setUp() {
        tipoSalidaDTO = new TipoSalidaDTO(
                1L, "Cita Médica", "Salida por cita médica", true
        );

        tipoSalidaRequest = new TipoSalidaRequest(
                "Cita Médica", "Salida por cita médica", true
        );

        tipoSalidaPage = new PageImpl<>(Collections.singletonList(tipoSalidaDTO));
    }

    @Test
    void testCreate() throws Exception {
        when(service.create(any(TipoSalidaRequest.class))).thenReturn(tipoSalidaDTO);

        mockMvc.perform(post("/api/tipo-salida")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(tipoSalidaRequest)))
                .andExpect(status().isCreated())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.idTipoSalida").value(1))
                .andExpect(jsonPath("$.nombre").value("Cita Médica"))
                .andExpect(jsonPath("$.descripcion").value("Salida por cita médica"))
                .andExpect(jsonPath("$.goceHaberes").value(true));

        verify(service).create(any(TipoSalidaRequest.class));
    }

    @Test
    void testFindById() throws Exception {
        when(service.findById(1L)).thenReturn(tipoSalidaDTO);

        mockMvc.perform(get("/api/tipo-salida/1"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.idTipoSalida").value(1))
                .andExpect(jsonPath("$.nombre").value("Cita Médica"))
                .andExpect(jsonPath("$.goceHaberes").value(true));

        verify(service).findById(1L);
    }

    @Test
    void testFindAll() throws Exception {
        when(service.findAll(any(Pageable.class))).thenReturn(tipoSalidaPage);

        mockMvc.perform(get("/api/tipo-salida")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.content[0].idTipoSalida").value(1))
                .andExpect(jsonPath("$.content[0].nombre").value("Cita Médica"));

        verify(service).findAll(any(Pageable.class));
    }

    @Test
    void testUpdate() throws Exception {
        when(service.update(eq(1L), any(TipoSalidaRequest.class))).thenReturn(tipoSalidaDTO);

        mockMvc.perform(put("/api/tipo-salida/1")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(tipoSalidaRequest)))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.idTipoSalida").value(1));

        verify(service).update(eq(1L), any(TipoSalidaRequest.class));
    }

    @Test
    void testDelete() throws Exception {
        doNothing().when(service).delete(1L);

        mockMvc.perform(delete("/api/tipo-salida/1")
                        .with(csrf()))
                .andExpect(status().isNoContent());

        verify(service).delete(1L);
    }
}
