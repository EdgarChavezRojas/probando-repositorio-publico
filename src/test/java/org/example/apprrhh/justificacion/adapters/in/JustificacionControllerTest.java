package org.example.apprrhh.justificacion.adapters.in;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.apprrhh.justificacion.application.JustificacionService;
import org.example.apprrhh.justificacion.application.dto.JustificacionDTO;
import org.example.apprrhh.justificacion.application.dto.JustificacionDecisionRequest;
import org.example.apprrhh.justificacion.application.dto.JustificacionRequest;
import org.example.apprrhh.justificacion.domain.EstadoJustificacion;
import org.example.apprrhh.justificacion.domain.TipoJustificacion;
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

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(JustificacionController.class)
class JustificacionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private JustificacionService service;
    @MockBean
    private org.example.apprrhh.LogSistema.application.LogSistemaService logSistemaService;

    @MockBean
    private org.example.apprrhh.notificacion.infrastructure.AlertingService alertingService;
    @Autowired
    private ObjectMapper objectMapper;

    private JustificacionRequest justificacionRequest;
    private JustificacionDTO justificacionDTO;
    private JustificacionDecisionRequest decisionRequest;

    @BeforeEach
    void setUp() {
        justificacionRequest = new JustificacionRequest(
                1L,
                1L,
                1L,
                "TARDANZA",
                "Retraso por transporte público"
        );

        justificacionDTO = new JustificacionDTO(
                1L,
                1L,
                1L,
                1L,
                TipoJustificacion.TARDANZA,
                "Retraso por transporte público",
                EstadoJustificacion.PENDIENTE,
                null
        );

        decisionRequest = new JustificacionDecisionRequest(
                2L,
                "APROBADA"
        );
    }

    @Test
    @WithMockUser(roles = "USER")
    void testCrear() throws Exception {
        when(service.crear(any(JustificacionRequest.class))).thenReturn(justificacionDTO);

        mockMvc.perform(post("/api/justificaciones")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(justificacionRequest)))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.idJust").value(1L))
                .andExpect(jsonPath("$.idEmpleado").value(1L))
                .andExpect(jsonPath("$.tipo").value("TARDANZA"))
                .andExpect(jsonPath("$.motivo").value("Retraso por transporte público"))
                .andExpect(jsonPath("$.estado").value("PENDIENTE"));

        verify(service).crear(any(JustificacionRequest.class));
    }

    @Test
    @WithMockUser(roles = "USER")
    void testDecidir() throws Exception {
        JustificacionDTO justificacionAprobada = new JustificacionDTO(
                1L, 1L, 1L, 1L, TipoJustificacion.TARDANZA,
                "Retraso por transporte público", EstadoJustificacion.APROBADA, 2L
        );

        when(service.decidir(eq(1L), any(JustificacionDecisionRequest.class))).thenReturn(justificacionAprobada);

        mockMvc.perform(put("/api/justificaciones/1/decidir")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(decisionRequest)))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.estado").value("APROBADA"))
                .andExpect(jsonPath("$.aprobadoPor").value(2L));

        verify(service).decidir(eq(1L), any(JustificacionDecisionRequest.class));
    }

    @Test
    @WithMockUser(roles = "USER")
    void testActualizar() throws Exception {
        when(service.actualizar(eq(1L), any(JustificacionRequest.class))).thenReturn(justificacionDTO);

        mockMvc.perform(put("/api/justificaciones/1")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(justificacionRequest)))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.idJust").value(1L))
                .andExpect(jsonPath("$.motivo").value("Retraso por transporte público"));

        verify(service).actualizar(eq(1L), any(JustificacionRequest.class));
    }

    @Test
    @WithMockUser(roles = "USER")
    void testEliminar() throws Exception {
        doNothing().when(service).eliminar(1L);

        mockMvc.perform(delete("/api/justificaciones/1")
                        .with(csrf()))
                .andExpect(status().isNoContent());

        verify(service).eliminar(1L);
    }

    @Test
    @WithMockUser(roles = "USER")
    void testListarPorEmpleado() throws Exception {
        Pageable pageable = PageRequest.of(0, 10);
        Page<JustificacionDTO> page = new PageImpl<>(List.of(justificacionDTO), pageable, 1);

        when(service.listarPorEmpleado(eq(1L), any(Pageable.class))).thenReturn(page);

        mockMvc.perform(get("/api/justificaciones/empleado/1")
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
    void testListarPorEstado() throws Exception {
        Pageable pageable = PageRequest.of(0, 10);
        Page<JustificacionDTO> page = new PageImpl<>(List.of(justificacionDTO), pageable, 1);

        when(service.listarPorEstado(eq("PENDIENTE"), any(Pageable.class))).thenReturn(page);

        mockMvc.perform(get("/api/justificaciones/estado/PENDIENTE")
                        .with(csrf())
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content[0].estado").value("PENDIENTE"))
                .andExpect(jsonPath("$.totalElements").value(1));

        verify(service).listarPorEstado(eq("PENDIENTE"), any(Pageable.class));
    }

    @Test
    @WithMockUser(roles = "USER")
    void testObtenerPorEmpleadoYEstado() throws Exception {
        Pageable pageable = PageRequest.of(0, 10);
        Page<JustificacionDTO> page = new PageImpl<>(List.of(justificacionDTO), pageable, 1);

        when(service.obtenerPorEmpleadoYEstado(eq(1L), eq(EstadoJustificacion.PENDIENTE), any(Pageable.class)))
                .thenReturn(page);

        mockMvc.perform(get("/api/justificaciones/empleado/1/estado/PENDIENTE")
                        .with(csrf())
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content[0].idEmpleado").value(1L))
                .andExpect(jsonPath("$.content[0].estado").value("PENDIENTE"))
                .andExpect(jsonPath("$.totalElements").value(1));

        verify(service).obtenerPorEmpleadoYEstado(eq(1L), eq(EstadoJustificacion.PENDIENTE), any(Pageable.class));
    }

    @Test
    @WithMockUser(roles = "USER")
    void testListar() throws Exception {
        Pageable pageable = PageRequest.of(0, 10);
        Page<JustificacionDTO> page = new PageImpl<>(List.of(justificacionDTO), pageable, 1);

        when(service.listar(any(Pageable.class))).thenReturn(page);

        mockMvc.perform(get("/api/justificaciones")
                        .with(csrf())
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content[0].idJust").value(1L))
                .andExpect(jsonPath("$.totalElements").value(1));

        verify(service).listar(any(Pageable.class));
    }
}
