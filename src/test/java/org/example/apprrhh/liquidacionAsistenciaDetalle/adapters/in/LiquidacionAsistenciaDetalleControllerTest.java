package org.example.apprrhh.liquidacionAsistenciaDetalle.adapters.in;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.apprrhh.liquidacionAsistenciaDetalle.application.LiquidacionAsistenciaDetalleService;
import org.example.apprrhh.liquidacionAsistenciaDetalle.application.dto.LiquidacionAsistenciaDetalleDTO;
import org.example.apprrhh.liquidacionAsistenciaDetalle.application.dto.LiquidacionAsistenciaDetalleRequest;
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

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(LiquidacionAsistenciaDetalleController.class)
class LiquidacionAsistenciaDetalleControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private LiquidacionAsistenciaDetalleService service;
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
        LiquidacionAsistenciaDetalleRequest request = new LiquidacionAsistenciaDetalleRequest(
                1L,
                1L,
                30,
                50.0,
                60,
                75.0,
                5
        );

        LiquidacionAsistenciaDetalleDTO response = new LiquidacionAsistenciaDetalleDTO(
                1L,
                1L,
                1L,
                30,
                50.0,
                60,
                75.0,
                5
        );

        when(service.crear(any(LiquidacionAsistenciaDetalleRequest.class))).thenReturn(response);

        // When & Then
        mockMvc.perform(post("/api/liquidacion-detalle")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idLiquidacionAsistenciaDetalle").value(1L))
                .andExpect(jsonPath("$.idLiquidacionAsistencia").value(1L))
                .andExpect(jsonPath("$.idEmpleado").value(1L))
                .andExpect(jsonPath("$.tardanzaMin").value(30))
                .andExpect(jsonPath("$.descuentoMonto").value(50.0));
    }

    @Test
    @WithMockUser
    void testActualizar() throws Exception {
        // Given
        LiquidacionAsistenciaDetalleRequest request = new LiquidacionAsistenciaDetalleRequest(
                1L,
                1L,
                45,
                60.0,
                90,
                100.0,
                10
        );

        LiquidacionAsistenciaDetalleDTO response = new LiquidacionAsistenciaDetalleDTO(
                1L,
                1L,
                1L,
                45,
                60.0,
                90,
                100.0,
                10
        );

        when(service.actualizar(eq(1L), any(LiquidacionAsistenciaDetalleRequest.class))).thenReturn(response);

        // When & Then
        mockMvc.perform(put("/api/liquidacion-detalle/1")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tardanzaMin").value(45))
                .andExpect(jsonPath("$.descuentoMonto").value(60.0));
    }

    @Test
    @WithMockUser
    void testEliminar() throws Exception {
        // Given
        doNothing().when(service).eliminar(1L);

        // When & Then
        mockMvc.perform(delete("/api/liquidacion-detalle/1")
                        .with(csrf()))
                .andExpect(status().isNoContent());
    }

    @Test
    @WithMockUser
    void testListar() throws Exception {
        // Given
        LiquidacionAsistenciaDetalleDTO dto = new LiquidacionAsistenciaDetalleDTO(
                1L,
                1L,
                1L,
                30,
                50.0,
                60,
                75.0,
                5
        );

        Page<LiquidacionAsistenciaDetalleDTO> page = new PageImpl<>(List.of(dto), PageRequest.of(0, 10), 1);
        when(service.listar(any(Pageable.class))).thenReturn(page);

        // When & Then
        mockMvc.perform(get("/api/liquidacion-detalle")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].idLiquidacionAsistenciaDetalle").value(1L))
                .andExpect(jsonPath("$.content[0].tardanzaMin").value(30));
    }

    @Test
    @WithMockUser
    void testListarPorEmpleado() throws Exception {
        // Given
        LiquidacionAsistenciaDetalleDTO dto = new LiquidacionAsistenciaDetalleDTO(
                1L,
                1L,
                1L,
                30,
                50.0,
                60,
                75.0,
                5
        );

        Page<LiquidacionAsistenciaDetalleDTO> page = new PageImpl<>(List.of(dto), PageRequest.of(0, 10), 1);
        when(service.listarPorEmpleado(eq(1L), any(Pageable.class))).thenReturn(page);

        // When & Then
        mockMvc.perform(get("/api/liquidacion-detalle/empleado/1")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].idEmpleado").value(1L))
                .andExpect(jsonPath("$.content[0].tardanzaMin").value(30));
    }
}
