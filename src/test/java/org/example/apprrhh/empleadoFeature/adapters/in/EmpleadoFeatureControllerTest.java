package org.example.apprrhh.empleadoFeature.adapters.in;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.apprrhh.empleadoFeature.application.EmpleadoFeatureService;
import org.example.apprrhh.empleadoFeature.application.dto.EmpleadoFeatureDTO;
import org.example.apprrhh.empleadoFeature.application.dto.EmpleadoFeatureRequest;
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

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(EmpleadoFeatureController.class)
class EmpleadoFeatureControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private EmpleadoFeatureService service;
    @MockBean
    private org.example.apprrhh.LogSistema.application.LogSistemaService logSistemaService;

    @MockBean
    private org.example.apprrhh.notificacion.infrastructure.AlertingService alertingService;
    @Autowired
    private ObjectMapper objectMapper;

    private EmpleadoFeatureRequest empleadoFeatureRequest;
    private EmpleadoFeatureDTO empleadoFeatureDTO;

    @BeforeEach
    void setUp() {
        LocalDateTime timestamp = LocalDateTime.of(2024, 1, 1, 10, 0, 0);

        empleadoFeatureRequest = new EmpleadoFeatureRequest(
                1L,
                1L,
                "{\"skill\": \"Java\", \"level\": 5}",
                timestamp
        );

        empleadoFeatureDTO = new EmpleadoFeatureDTO(
                1L,
                1L,
                "{\"skill\": \"Java\", \"level\": 5}",
                timestamp
        );
    }

    @Test
    @WithMockUser(roles = "USER")
    void testCrear() throws Exception {
        when(service.crear(any(EmpleadoFeatureRequest.class))).thenReturn(empleadoFeatureDTO);

        mockMvc.perform(post("/api/empleado-feature")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(empleadoFeatureRequest)))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.idEmpleado").value(1L))
                .andExpect(jsonPath("$.idFeature").value(1L))
                .andExpect(jsonPath("$.valorJson").value("{\"skill\": \"Java\", \"level\": 5}"));

        verify(service).crear(any(EmpleadoFeatureRequest.class));
    }

    @Test
    @WithMockUser(roles = "USER")
    void testObtener() throws Exception {
        when(service.obtener(1L, 1L)).thenReturn(empleadoFeatureDTO);

        mockMvc.perform(get("/api/empleado-feature/1/1")
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.idEmpleado").value(1L))
                .andExpect(jsonPath("$.idFeature").value(1L))
                .andExpect(jsonPath("$.valorJson").value("{\"skill\": \"Java\", \"level\": 5}"));

        verify(service).obtener(1L, 1L);
    }

    @Test
    @WithMockUser(roles = "USER")
    void testListar() throws Exception {
        Pageable pageable = PageRequest.of(0, 10);
        Page<EmpleadoFeatureDTO> page = new PageImpl<>(List.of(empleadoFeatureDTO), pageable, 1);

        when(service.listar(any(Pageable.class))).thenReturn(page);

        mockMvc.perform(get("/api/empleado-feature")
                        .with(csrf())
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content[0].idEmpleado").value(1L))
                .andExpect(jsonPath("$.content[0].idFeature").value(1L))
                .andExpect(jsonPath("$.totalElements").value(1));

        verify(service).listar(any(Pageable.class));
    }

    @Test
    @WithMockUser(roles = "USER")
    void testEliminar() throws Exception {
        doNothing().when(service).eliminar(1L, 1L);

        mockMvc.perform(delete("/api/empleado-feature/1/1")
                        .with(csrf()))
                .andExpect(status().isNoContent());

        verify(service).eliminar(1L, 1L);
    }

    @Test
    @WithMockUser(roles = "USER")
    void testObtenerUltimo() throws Exception {
        when(service.obtenerUltimoValor(1L, 1L)).thenReturn(Optional.of(empleadoFeatureDTO));

        mockMvc.perform(get("/api/empleado-feature/1/1/ultimo")
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.idEmpleado").value(1L))
                .andExpect(jsonPath("$.idFeature").value(1L));

        verify(service).obtenerUltimoValor(1L, 1L);
    }

    @Test
    @WithMockUser(roles = "USER")
    void testObtenerUltimoNoEncontrado() throws Exception {
        when(service.obtenerUltimoValor(1L, 1L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/empleado-feature/1/1/ultimo")
                        .with(csrf()))
                .andExpect(status().isNotFound());

        verify(service).obtenerUltimoValor(1L, 1L);
    }

    @Test
    @WithMockUser(roles = "USER")
    void testFiltrarPorEmpleadoYFechas() throws Exception {
        Pageable pageable = PageRequest.of(0, 10);
        Page<EmpleadoFeatureDTO> page = new PageImpl<>(List.of(empleadoFeatureDTO), pageable, 1);
        LocalDateTime desde = LocalDateTime.of(2024, 1, 1, 0, 0);
        LocalDateTime hasta = LocalDateTime.of(2024, 12, 31, 23, 59);

        when(service.filtrarPorEmpleadoYFechas(eq(1L), any(LocalDateTime.class), any(LocalDateTime.class), any(Pageable.class)))
                .thenReturn(page);

        mockMvc.perform(get("/api/empleado-feature/1/rango")
                        .with(csrf())
                        .param("desde", "2024-01-01T00:00:00")
                        .param("hasta", "2024-12-31T23:59:00")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.totalElements").value(1));

        verify(service).filtrarPorEmpleadoYFechas(eq(1L), any(LocalDateTime.class), any(LocalDateTime.class), any(Pageable.class));
    }

    @Test
    @WithMockUser(roles = "USER")
    void testListarPorEmpleado() throws Exception {
        Pageable pageable = PageRequest.of(0, 10);
        Page<EmpleadoFeatureDTO> page = new PageImpl<>(List.of(empleadoFeatureDTO), pageable, 1);

        when(service.listarPorEmpleado(eq(1L), any(Pageable.class))).thenReturn(page);

        mockMvc.perform(get("/api/empleado-feature/empleado/1")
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
    void testListarPorFeature() throws Exception {
        Pageable pageable = PageRequest.of(0, 10);
        Page<EmpleadoFeatureDTO> page = new PageImpl<>(List.of(empleadoFeatureDTO), pageable, 1);

        when(service.listarPorFeature(eq(1L), any(Pageable.class))).thenReturn(page);

        mockMvc.perform(get("/api/empleado-feature/feature/1")
                        .with(csrf())
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content[0].idFeature").value(1L))
                .andExpect(jsonPath("$.totalElements").value(1));

        verify(service).listarPorFeature(eq(1L), any(Pageable.class));
    }
}
