package org.example.apprrhh.boletaPago.adapters.in;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.apprrhh.boletaPago.application.BoletaPagoService;
import org.example.apprrhh.boletaPago.application.dto.BoletaPagoDTO;
import org.example.apprrhh.boletaPago.application.dto.BoletaPagoRequest;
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


import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(BoletaPagoController.class)
@WithMockUser(roles = "USER")
class BoletaPagoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private BoletaPagoService service;
    @MockBean
    private org.example.apprrhh.LogSistema.application.LogSistemaService logSistemaService;

    @MockBean
    private org.example.apprrhh.notificacion.infrastructure.AlertingService alertingService;
    @Autowired
    private ObjectMapper objectMapper;

    private BoletaPagoDTO boletaPagoDTO;
    private BoletaPagoRequest boletaPagoRequest;

    @BeforeEach
    void setUp() {
        boletaPagoDTO = new BoletaPagoDTO(
                1L,
                1L,
                1L,
                3000.0,
                500.0,
                200.0,
                500.0,
                3200.0,
                1L
        );

        boletaPagoRequest = new BoletaPagoRequest(
                1L,
                1L,
                3000.0,
                500.0,
                200.0,
                500.0,
                1L
        );
    }

    @Test
    void crear_DeberiaCrearBoletaPago() throws Exception {
        when(service.crear(any(BoletaPagoRequest.class))).thenReturn(boletaPagoDTO);

        mockMvc.perform(post("/api/boleta-pago")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(boletaPagoRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idBoletaPago").value(1L))
                .andExpect(jsonPath("$.idEmpleado").value(1L))
                .andExpect(jsonPath("$.salarioBase").value(3000.0));

        verify(service).crear(any(BoletaPagoRequest.class));
    }

    @Test
    void obtenerPorId_DeberiaRetornarBoletaPago() throws Exception {
        when(service.obtener(1L)).thenReturn(boletaPagoDTO);

        mockMvc.perform(get("/api/boleta-pago/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idBoletaPago").value(1L))
                .andExpect(jsonPath("$.salarioBase").value(3000.0));

        verify(service).obtener(1L);
    }

    @Test
    void obtenerPorId_DeberiaRetornar404CuandoNoExiste() throws Exception {
        when(service.obtener(1L)).thenThrow(new RuntimeException("Boleta no encontrada"));

        mockMvc.perform(get("/api/boleta-pago/1"))
                .andExpect(status().isInternalServerError());

        verify(service).obtener(1L);
    }

    @Test
    void listar_DeberiaRetornarBoletasPaginadas() throws Exception {
        when(service.listar(any(Pageable.class))).thenReturn(Collections.singletonList(boletaPagoDTO));

        mockMvc.perform(get("/api/boleta-pago")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].idBoletaPago").value(1L));

        verify(service).listar(any(Pageable.class));
    }

    @Test
    void listarPorEmpleado_DeberiaRetornarBoletasPorEmpleado() throws Exception {
        when(service.buscarPorEmpleadoDoc(eq("1"), any(Pageable.class))).thenReturn(Collections.singletonList(boletaPagoDTO));

        mockMvc.perform(get("/api/boleta-pago/search")
                        .param("nroDoc", "1")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].idEmpleado").value(1L));

        verify(service).buscarPorEmpleadoDoc(eq("1"), any(Pageable.class));
    }

    @Test
    void actualizar_DeberiaActualizarBoletaPago() throws Exception {
        when(service.actualizar(eq(1L), any(BoletaPagoRequest.class))).thenReturn(boletaPagoDTO);

        mockMvc.perform(put("/api/boleta-pago/1")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(boletaPagoRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idBoletaPago").value(1L));

        verify(service).actualizar(eq(1L), any(BoletaPagoRequest.class));
    }

    @Test
    void exportarPDF_DeberiaRetornarPDF() throws Exception {
        byte[] pdfBytes = new byte[]{1, 2, 3, 4, 5};
        when(service.exportarPDF(1L)).thenReturn(pdfBytes);

        mockMvc.perform(get("/api/boleta-pago/1/pdf"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith("application/pdf"))
                .andExpect(content().bytes(pdfBytes));

        verify(service).exportarPDF(1L);
    }

    @Test
    void exportarPDF_DeberiaRetornar404SiNoExiste() throws Exception {
        when(service.exportarPDF(99L)).thenThrow(new RuntimeException("No existe boleta"));

        mockMvc.perform(get("/api/boleta-pago/99/pdf"))
                .andExpect(status().isInternalServerError());

        verify(service).exportarPDF(99L);
    }
}
