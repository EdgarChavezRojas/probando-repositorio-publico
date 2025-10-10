package org.example.apprrhh.boletaDeduccion.adapters.in;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.apprrhh.boletaDeduccion.application.BoletaDeduccionService;
import org.example.apprrhh.boletaDeduccion.application.dto.BoletaDeduccionDTO;
import org.example.apprrhh.boletaDeduccion.application.dto.BoletaDeduccionRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(BoletaDeduccionController.class)
@WithMockUser(roles = "USER")
class BoletaDeduccionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private BoletaDeduccionService service;
    @MockBean
    private org.example.apprrhh.LogSistema.application.LogSistemaService logSistemaService;

    @MockBean
    private org.example.apprrhh.notificacion.infrastructure.AlertingService alertingService;
    @Autowired
    private ObjectMapper objectMapper;

    private BoletaDeduccionDTO boletaDeduccionDTO;
    private BoletaDeduccionRequest boletaDeduccionRequest;

    @BeforeEach
    void setUp() {
        boletaDeduccionDTO = new BoletaDeduccionDTO(
                1L,
                1L,
                200.0
        );

        boletaDeduccionRequest = new BoletaDeduccionRequest(
                1L,
                1L,
                200.0
        );
    }

    @Test
    void crear_DeberiaCrearBoletaDeduccion() throws Exception {
        when(service.crear(any(BoletaDeduccionRequest.class))).thenReturn(boletaDeduccionDTO);

        mockMvc.perform(post("/api/boleta-deduccion")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(boletaDeduccionRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.idBoleta").value(1L))
                .andExpect(jsonPath("$.idDeduccion").value(1L))
                .andExpect(jsonPath("$.monto").value(200.0));

        verify(service).crear(any(BoletaDeduccionRequest.class));
    }

    @Test
    void obtenerPorId_DeberiaRetornarBoletaDeduccion() throws Exception {
        when(service.obtenerPorId(1L, 1L)).thenReturn(Optional.of(boletaDeduccionDTO));

        mockMvc.perform(get("/api/boleta-deduccion/1/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idBoleta").value(1L))
                .andExpect(jsonPath("$.idDeduccion").value(1L));

        verify(service).obtenerPorId(1L, 1L);
    }

    @Test
    void obtenerPorId_DeberiaRetornar404CuandoNoExiste() throws Exception {
        when(service.obtenerPorId(1L, 1L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/boleta-deduccion/1/1"))
                .andExpect(status().isNotFound());

        verify(service).obtenerPorId(1L, 1L);
    }

    @Test
    void listar_DeberiaRetornarTodasLasBoletasDeducciones() throws Exception {
        List<BoletaDeduccionDTO> boletasDeducciones = Collections.singletonList(boletaDeduccionDTO);
        when(service.listarTodos(any(Pageable.class))).thenReturn(boletasDeducciones);

        mockMvc.perform(get("/api/boleta-deduccion")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].idBoleta").value(1L))
                .andExpect(jsonPath("$[0].idDeduccion").value(1L));

        verify(service).listarTodos(any(Pageable.class));
    }

    @Test
    void eliminar_DeberiaEliminarBoletaDeduccion() throws Exception {
        doNothing().when(service).eliminar(1L, 1L);

        mockMvc.perform(delete("/api/boleta-deduccion/1/1")
                        .with(csrf()))
                .andExpect(status().isNoContent());

        verify(service).eliminar(1L, 1L);
    }
}
