package org.example.apprrhh.liquidacionAsistencia.adapters.in;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.apprrhh.liquidacionAsistencia.application.LiquidacionAsistenciaService;
import org.example.apprrhh.liquidacionAsistencia.application.dto.LiquidacionAsistenciaDTO;
import org.example.apprrhh.liquidacionAsistencia.application.dto.LiquidacionAsistenciaRequest;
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

import java.time.LocalDate;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(LiquidacionAsistenciaController.class)
class LiquidacionAsistenciaControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private LiquidacionAsistenciaService service;
    @MockBean
    private org.example.apprrhh.LogSistema.application.LogSistemaService logSistemaService;

    @MockBean
    private org.example.apprrhh.notificacion.infrastructure.AlertingService alertingService;
    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @WithMockUser
    void testCrear() throws Exception {
        // Given
        LiquidacionAsistenciaRequest request = new LiquidacionAsistenciaRequest(
                1L,
                "2024-01",
                LocalDate.of(2024, 1, 31),
                "PENDIENTE"
        );

        LiquidacionAsistenciaDTO response = new LiquidacionAsistenciaDTO(
                1L,
                1L,
                "2024-01",
                LocalDate.of(2024, 1, 31),
                "PENDIENTE"
        );

        when(service.crear(any(LiquidacionAsistenciaRequest.class))).thenReturn(response);

        // When & Then
        mockMvc.perform(post("/api/liquidaciones")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idLiquidacionAsistencia").value(1L))
                .andExpect(jsonPath("$.idNomina").value(1L))
                .andExpect(jsonPath("$.periodo").value("2024-01"))
                .andExpect(jsonPath("$.estado").value("PENDIENTE"));
    }

    @Test
    @WithMockUser
    void testObtenerTodos() throws Exception {
        // Given
        LiquidacionAsistenciaDTO dto = new LiquidacionAsistenciaDTO(
                1L,
                1L,
                "2024-01",
                LocalDate.of(2024, 1, 31),
                "PENDIENTE"
        );

        Page<LiquidacionAsistenciaDTO> page = new PageImpl<>(List.of(dto), PageRequest.of(0, 10), 1);
        when(service.obtenerTodos(any(Pageable.class))).thenReturn(page);

        // When & Then
        mockMvc.perform(get("/api/liquidaciones")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].idLiquidacionAsistencia").value(1L))
                .andExpect(jsonPath("$.content[0].periodo").value("2024-01"));
    }

    @Test
    @WithMockUser
    void testObtenerPorId() throws Exception {
        // Given
        LiquidacionAsistenciaDTO dto = new LiquidacionAsistenciaDTO(
                1L,
                1L,
                "2024-01",
                LocalDate.of(2024, 1, 31),
                "PENDIENTE"
        );

        when(service.obtenerPorId(1L)).thenReturn(dto);

        // When & Then
        mockMvc.perform(get("/api/liquidaciones/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idLiquidacionAsistencia").value(1L))
                .andExpect(jsonPath("$.periodo").value("2024-01"));
    }

    @Test
    @WithMockUser
    void testActualizar() throws Exception {
        // Given
        LiquidacionAsistenciaRequest request = new LiquidacionAsistenciaRequest(
                1L,
                "2024-02",
                LocalDate.of(2024, 2, 29),
                "PROCESADO"
        );

        LiquidacionAsistenciaDTO response = new LiquidacionAsistenciaDTO(
                1L,
                1L,
                "2024-02",
                LocalDate.of(2024, 2, 29),
                "PROCESADO"
        );

        when(service.actualizar(eq(1L), any(LiquidacionAsistenciaRequest.class))).thenReturn(response);

        // When & Then
        mockMvc.perform(put("/api/liquidaciones/1")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.periodo").value("2024-02"))
                .andExpect(jsonPath("$.estado").value("PROCESADO"));
    }

    @Test
    @WithMockUser
    void testEliminar() throws Exception {
        // Given
        doNothing().when(service).eliminar(1L);

        // When & Then
        mockMvc.perform(delete("/api/liquidaciones/1")
                        .with(csrf()))
                .andExpect(status().isNoContent());
    }
}
