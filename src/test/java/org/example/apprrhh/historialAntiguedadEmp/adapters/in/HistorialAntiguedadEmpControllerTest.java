package org.example.apprrhh.historialAntiguedadEmp.adapters.in;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.apprrhh.historialAntiguedadEmp.application.HistorialAntiguedadEmpService;
import org.example.apprrhh.historialAntiguedadEmp.application.dto.HistorialAntiguedadEmpDTO;
import org.example.apprrhh.historialAntiguedadEmp.application.dto.HistorialAntiguedadEmpRequest;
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

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(HistorialAntiguedadEmpController.class)
class HistorialAntiguedadEmpControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private HistorialAntiguedadEmpService service;
    @MockBean
    private org.example.apprrhh.LogSistema.application.LogSistemaService logSistemaService;

    @MockBean
    private org.example.apprrhh.notificacion.infrastructure.AlertingService alertingService;
    @Autowired
    private ObjectMapper objectMapper;

    private HistorialAntiguedadEmpRequest historialRequest;
    private HistorialAntiguedadEmpDTO historialDTO;

    @BeforeEach
    void setUp() {
        historialRequest = new HistorialAntiguedadEmpRequest(
                1L,
                5,
                new BigDecimal("15.5"),
                "2024-01"
        );

        historialDTO = new HistorialAntiguedadEmpDTO(
                1L,
                1L,
                5,
                new BigDecimal("15.5"),
                "2024-01"
        );
    }

    @Test
    @WithMockUser(roles = "USER")
    void testCrear() throws Exception {
        when(service.crear(any(HistorialAntiguedadEmpRequest.class))).thenReturn(historialDTO);

        mockMvc.perform(post("/api/historial-antiguedad")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(historialRequest)))
                .andExpect(status().isCreated())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.idHist").value(1L))
                .andExpect(jsonPath("$.idEmpleado").value(1L))
                .andExpect(jsonPath("$.aniosCalc").value(5))
                .andExpect(jsonPath("$.porcentajeAplicado").value(15.5))
                .andExpect(jsonPath("$.periodo").value("2024-01"));

        verify(service).crear(any(HistorialAntiguedadEmpRequest.class));
    }

    @Test
    @WithMockUser(roles = "USER")
    void testListar() throws Exception {
        Pageable pageable = PageRequest.of(0, 10);
        Page<HistorialAntiguedadEmpDTO> page = new PageImpl<>(List.of(historialDTO), pageable, 1);

        when(service.listar(any(Pageable.class))).thenReturn(page);

        mockMvc.perform(get("/api/historial-antiguedad")
                        .with(csrf())
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content[0].idHist").value(1L))
                .andExpect(jsonPath("$.content[0].idEmpleado").value(1L))
                .andExpect(jsonPath("$.totalElements").value(1));

        verify(service).listar(any(Pageable.class));
    }

    @Test
    @WithMockUser(roles = "USER")
    void testListarPorEmpleado() throws Exception {
        Pageable pageable = PageRequest.of(0, 10);
        Page<HistorialAntiguedadEmpDTO> page = new PageImpl<>(List.of(historialDTO), pageable, 1);

        when(service.listarPorEmpleado(eq(1L), any(Pageable.class))).thenReturn(page);

        mockMvc.perform(get("/api/historial-antiguedad/empleado/1")
                        .with(csrf())
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content[0].idEmpleado").value(1L))
                .andExpect(jsonPath("$.totalElements").value(1));

        verify(service).listarPorEmpleado(eq(1L), any(Pageable.class));
    }

    @Test
    @WithMockUser(roles = "USER")
    void testListarPorPeriodo() throws Exception {
        Pageable pageable = PageRequest.of(0, 10);
        Page<HistorialAntiguedadEmpDTO> page = new PageImpl<>(List.of(historialDTO), pageable, 1);

        when(service.listarPorPeriodo(eq("2024-01"), any(Pageable.class))).thenReturn(page);

        mockMvc.perform(get("/api/historial-antiguedad/periodo/2024-01")
                        .with(csrf())
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content[0].periodo").value("2024-01"))
                .andExpect(jsonPath("$.totalElements").value(1));

        verify(service).listarPorPeriodo(eq("2024-01"), any(Pageable.class));
    }

    @Test
    @WithMockUser(roles = "USER")
    void testActualizar() throws Exception {
        when(service.actualizar(eq(1L), any(HistorialAntiguedadEmpRequest.class))).thenReturn(historialDTO);

        mockMvc.perform(put("/api/historial-antiguedad/1")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(historialRequest)))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.idHist").value(1L))
                .andExpect(jsonPath("$.aniosCalc").value(5))
                .andExpect(jsonPath("$.porcentajeAplicado").value(15.5));

        verify(service).actualizar(eq(1L), any(HistorialAntiguedadEmpRequest.class));
    }

    @Test
    @WithMockUser(roles = "USER")
    void testEliminar() throws Exception {
        doNothing().when(service).eliminar(1L);

        mockMvc.perform(delete("/api/historial-antiguedad/1")
                        .with(csrf()))
                .andExpect(status().isNoContent());

        verify(service).eliminar(1L);
    }
}
