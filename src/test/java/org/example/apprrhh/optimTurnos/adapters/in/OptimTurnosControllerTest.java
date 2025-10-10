package org.example.apprrhh.optimTurnos.adapters.in;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.apprrhh.optimTurnos.application.OptimTurnosService;
import org.example.apprrhh.optimTurnos.application.dto.OptimTurnosDTO;
import org.example.apprrhh.optimTurnos.application.dto.OptimTurnosRequest;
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

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(OptimTurnosController.class)
@WithMockUser(roles = "USER")
class OptimTurnosControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private OptimTurnosService optimTurnosService;
    @MockBean
    private org.example.apprrhh.LogSistema.application.LogSistemaService logSistemaService;
    @MockBean
    private org.example.apprrhh.notificacion.infrastructure.AlertingService alertingService;
    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void crear_ShouldReturnCreatedOptimTurnos() throws Exception {
        // Given
        OptimTurnosRequest request = new OptimTurnosRequest(
                "2025-01",
                "{\"maxEmpleados\":50,\"minHoras\":8}",
                "{\"turnosOptimos\":25,\"eficiencia\":85.5}",
                1L
        );

        OptimTurnosDTO response = new OptimTurnosDTO(
                1L,
                "2025-01",
                "{\"maxEmpleados\":50,\"minHoras\":8}",
                "{\"turnosOptimos\":25,\"eficiencia\":85.5}",
                1L,
                LocalDateTime.of(2025, 1, 15, 10, 30)
        );

        when(optimTurnosService.crear(any(OptimTurnosRequest.class))).thenReturn(response);

        // When & Then
        mockMvc.perform(post("/api/optim-turnos")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.idOpt").value(1L))
                .andExpect(jsonPath("$.periodo").value("2025-01"))
                .andExpect(jsonPath("$.idModelo").value(1L));
    }

    @Test
    void actualizar_ShouldReturnUpdatedOptimTurnos() throws Exception {
        // Given
        Long id = 1L;
        OptimTurnosRequest request = new OptimTurnosRequest(
                "2025-02",
                "{\"maxEmpleados\":60,\"minHoras\":9}",
                "{\"turnosOptimos\":30,\"eficiencia\":90.0}",
                2L
        );

        OptimTurnosDTO response = new OptimTurnosDTO(
                1L,
                "2025-02",
                "{\"maxEmpleados\":60,\"minHoras\":9}",
                "{\"turnosOptimos\":30,\"eficiencia\":90.0}",
                2L,
                LocalDateTime.of(2025, 1, 15, 11, 0)
        );

        when(optimTurnosService.actualizar(eq(id), any(OptimTurnosRequest.class))).thenReturn(response);

        // When & Then
        mockMvc.perform(put("/api/optim-turnos/{id}", id)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.periodo").value("2025-02"))
                .andExpect(jsonPath("$.idModelo").value(2L));
    }

    @Test
    void eliminar_ShouldReturnNoContent() throws Exception {
        // Given
        Long id = 1L;

        // When & Then
        mockMvc.perform(delete("/api/optim-turnos/{id}", id)
                        .with(csrf()))
                .andExpect(status().isNoContent());
    }

    @Test
    void obtenerPorId_ShouldReturnOptimTurnos() throws Exception {
        // Given
        Long id = 1L;
        OptimTurnosDTO response = new OptimTurnosDTO(
                1L,
                "2025-01",
                "{\"maxEmpleados\":50}",
                "{\"turnosOptimos\":25}",
                1L,
                LocalDateTime.of(2025, 1, 15, 10, 30)
        );

        when(optimTurnosService.obtener(id)).thenReturn(response);

        // When & Then
        mockMvc.perform(get("/api/optim-turnos/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idOpt").value(1L))
                .andExpect(jsonPath("$.periodo").value("2025-01"));
    }

    @Test
    void listar_ShouldReturnPageOfOptimTurnos() throws Exception {
        // Given
        List<OptimTurnosDTO> optimizaciones = List.of(
                new OptimTurnosDTO(1L, "2025-01", "{}", "{}", 1L, LocalDateTime.of(2025, 1, 15, 10, 30)),
                new OptimTurnosDTO(2L, "2025-02", "{}", "{}", 2L, LocalDateTime.of(2025, 2, 15, 10, 30))
        );
        Page<OptimTurnosDTO> page = new PageImpl<>(optimizaciones, PageRequest.of(0, 10), optimizaciones.size());

        when(optimTurnosService.listar(any(Pageable.class))).thenReturn(page);

        // When & Then
        mockMvc.perform(get("/api/optim-turnos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content[0].periodo").value("2025-01"))
                .andExpect(jsonPath("$.content[1].periodo").value("2025-02"));
    }

    @Test
    void buscarPorPeriodo_ShouldReturnOptimizacionesByDateRange() throws Exception {
        // Given
        LocalDateTime desde = LocalDateTime.of(2025, 1, 1, 0, 0);
        LocalDateTime hasta = LocalDateTime.of(2025, 1, 31, 23, 59);

        List<OptimTurnosDTO> optimizaciones = List.of(
                new OptimTurnosDTO(1L, "2025-01", "{}", "{}", 1L, LocalDateTime.of(2025, 1, 15, 10, 30))
        );
        Page<OptimTurnosDTO> page = new PageImpl<>(optimizaciones, PageRequest.of(0, 10), optimizaciones.size());

        when(optimTurnosService.listarPorRangoFechas(eq(desde), eq(hasta), any(Pageable.class))).thenReturn(page);

        // When & Then
        mockMvc.perform(get("/api/optim-turnos/periodo")
                        .param("desde", "2025-01-01T00:00:00")
                        .param("hasta", "2025-01-31T23:59:00"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content[0].periodo").value("2025-01"));
    }

    @Test
    void obtenerResumenPorPeriodo_ShouldReturnResumen() throws Exception {
        // Given
        List<String> resumen = List.of(
                "2025-01: 15 optimizaciones",
                "2025-02: 12 optimizaciones",
                "2025-03: 18 optimizaciones"
        );

        when(optimTurnosService.obtenerResumenPorPeriodo()).thenReturn(resumen);

        // When & Then
        mockMvc.perform(get("/api/optim-turnos/resumen"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0]").value("2025-01: 15 optimizaciones"))
                .andExpect(jsonPath("$[1]").value("2025-02: 12 optimizaciones"));
    }

    @Test
    void listarPorPeriodo_ShouldReturnOptimizacionesByPeriod() throws Exception {
        // Given
        String periodo = "2025-01";
        List<OptimTurnosDTO> optimizaciones = List.of(
                new OptimTurnosDTO(1L, "2025-01", "{}", "{}", 1L, LocalDateTime.of(2025, 1, 15, 10, 30)),
                new OptimTurnosDTO(2L, "2025-01", "{}", "{}", 2L, LocalDateTime.of(2025, 1, 16, 10, 30))
        );
        Page<OptimTurnosDTO> page = new PageImpl<>(optimizaciones, PageRequest.of(0, 10), optimizaciones.size());

        when(optimTurnosService.listarPorPeriodo(eq(periodo), any(Pageable.class))).thenReturn(page);

        // When & Then
        mockMvc.perform(get("/api/optim-turnos/periodo/{periodo}", periodo))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content[0].periodo").value("2025-01"))
                .andExpect(jsonPath("$.content[1].periodo").value("2025-01"));
    }

    @Test
    void listarPorModelo_ShouldReturnOptimizacionesByModel() throws Exception {
        // Given
        Long idModelo = 1L;
        List<OptimTurnosDTO> optimizaciones = List.of(
                new OptimTurnosDTO(1L, "2025-01", "{}", "{}", 1L, LocalDateTime.of(2025, 1, 15, 10, 30)),
                new OptimTurnosDTO(3L, "2025-03", "{}", "{}", 1L, LocalDateTime.of(2025, 3, 15, 10, 30))
        );
        Page<OptimTurnosDTO> page = new PageImpl<>(optimizaciones, PageRequest.of(0, 10), optimizaciones.size());

        when(optimTurnosService.listarPorModelo(eq(idModelo), any(Pageable.class))).thenReturn(page);

        // When & Then
        mockMvc.perform(get("/api/optim-turnos/modelo/{idModelo}", idModelo))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content[0].idModelo").value(1L))
                .andExpect(jsonPath("$.content[1].idModelo").value(1L));
    }

    @Test
    void listarRecientes_ShouldReturnRecentOptimizaciones() throws Exception {
        // Given
        List<OptimTurnosDTO> optimizaciones = List.of(
                new OptimTurnosDTO(5L, "2025-01", "{}", "{}", 2L, LocalDateTime.of(2025, 1, 20, 10, 30)),
                new OptimTurnosDTO(4L, "2025-01", "{}", "{}", 1L, LocalDateTime.of(2025, 1, 19, 10, 30))
        );
        Page<OptimTurnosDTO> page = new PageImpl<>(optimizaciones, PageRequest.of(0, 10), optimizaciones.size());

        when(optimTurnosService.listarRecientes(any(Pageable.class))).thenReturn(page);

        // When & Then
        mockMvc.perform(get("/api/optim-turnos/recientes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content[0].idOpt").value(5L))
                .andExpect(jsonPath("$.content[1].idOpt").value(4L));
    }
}
