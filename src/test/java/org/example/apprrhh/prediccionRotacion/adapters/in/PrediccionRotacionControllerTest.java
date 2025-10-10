package org.example.apprrhh.prediccionRotacion.adapters.in;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.apprrhh.prediccionRotacion.application.PrediccionRotacionService;
import org.example.apprrhh.prediccionRotacion.application.dto.PrediccionRotacionDTO;
import org.example.apprrhh.prediccionRotacion.application.dto.PrediccionRotacionRequest;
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
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(PrediccionRotacionController.class)
@WithMockUser(roles = "USER")
class PrediccionRotacionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private PrediccionRotacionService prediccionRotacionService;
    @MockBean
    private org.example.apprrhh.LogSistema.application.LogSistemaService logSistemaService;
    @MockBean
    private org.example.apprrhh.notificacion.infrastructure.AlertingService alertingService;
    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void crear_ShouldReturnCreatedPrediccionRotacion() throws Exception {
        // Given
        PrediccionRotacionRequest request = new PrediccionRotacionRequest(
                1L,
                1L,
                0.75,
                LocalDateTime.of(2025, 1, 15, 10, 30),
                "{\"factores\":{\"antiguedad\":0.3,\"salario\":0.4,\"evaluacion\":0.3}}"
        );

        PrediccionRotacionDTO response = new PrediccionRotacionDTO(
                1L,
                1L,
                "12345678",
                1L,
                "Modelo Rotación v1.0",
                0.75,
                LocalDateTime.of(2025, 1, 15, 10, 30),
                Map.of("antiguedad", 0.3, "salario", 0.4, "evaluacion", 0.3)
        );

        when(prediccionRotacionService.crear(any(PrediccionRotacionRequest.class))).thenReturn(response);

        // When & Then
        mockMvc.perform(post("/api/prediccion-rotacion")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idPred").value(1L))
                .andExpect(jsonPath("$.idEmpleado").value(1L))
                .andExpect(jsonPath("$.probabilidad").value(0.75))
                .andExpect(jsonPath("$.nombreModelo").value("Modelo Rotación v1.0"));
    }

    @Test
    void listarPorEmpleado_ShouldReturnPrediccionesByEmpleado() throws Exception {
        // Given
        Long idEmpleado = 1L;
        List<PrediccionRotacionDTO> predicciones = List.of(
                new PrediccionRotacionDTO(1L, 1L, "12345678", 1L, "Modelo v1.0", 0.75,
                                        LocalDateTime.of(2025, 1, 15, 10, 30), Map.of()),
                new PrediccionRotacionDTO(2L, 1L, "12345678", 2L, "Modelo v2.0", 0.68,
                                        LocalDateTime.of(2025, 1, 20, 11, 0), Map.of())
        );
        Page<PrediccionRotacionDTO> page = new PageImpl<>(predicciones, PageRequest.of(0, 10), predicciones.size());

        when(prediccionRotacionService.listarPorEmpleado(eq(idEmpleado), any(Pageable.class))).thenReturn(page);

        // When & Then
        mockMvc.perform(get("/api/prediccion-rotacion/empleado/{idEmpleado}", idEmpleado))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content[0].idEmpleado").value(1L))
                .andExpect(jsonPath("$.content[1].probabilidad").value(0.68));
    }

    @Test
    void listarPorModelo_ShouldReturnPrediccionesByModelo() throws Exception {
        // Given
        Long idModelo = 1L;
        List<PrediccionRotacionDTO> predicciones = List.of(
                new PrediccionRotacionDTO(1L, 1L, "12345678", 1L, "Modelo v1.0", 0.75,
                                        LocalDateTime.of(2025, 1, 15, 10, 30), Map.of()),
                new PrediccionRotacionDTO(3L, 2L, "87654321", 1L, "Modelo v1.0", 0.82,
                                        LocalDateTime.of(2025, 1, 16, 9, 15), Map.of())
        );
        Page<PrediccionRotacionDTO> page = new PageImpl<>(predicciones, PageRequest.of(0, 10), predicciones.size());

        when(prediccionRotacionService.listarPorModelo(eq(idModelo), any(Pageable.class))).thenReturn(page);

        // When & Then
        mockMvc.perform(get("/api/prediccion-rotacion/modelo/{idModelo}", idModelo))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content[0].idModelo").value(1L))
                .andExpect(jsonPath("$.content[1].idModelo").value(1L));
    }

    @Test
    void promedioPorModelo_ShouldReturnAverageRisk() throws Exception {
        // Given
        Long idModelo = 1L;
        Double promedio = 0.72;

        when(prediccionRotacionService.promedioPorModelo(idModelo)).thenReturn(promedio);

        // When & Then
        mockMvc.perform(get("/api/prediccion-rotacion/modelo/{idModelo}/promedio", idModelo))
                .andExpect(status().isOk())
                .andExpect(content().string("0.72"));
    }

    @Test
    void consolidadoRiesgoPorEmpleado_ShouldReturnConsolidado() throws Exception {
        // Given
        List<Map<String, Object>> consolidado = List.of(
                Map.of("idEmpleado", 1L, "nroDoc", "12345678", "riesgoPromedio", 0.75, "ultimaPrediccion", "2025-01-15"),
                Map.of("idEmpleado", 2L, "nroDoc", "87654321", "riesgoPromedio", 0.68, "ultimaPrediccion", "2025-01-16")
        );

        when(prediccionRotacionService.consolidadoRiesgoPorEmpleado()).thenReturn(consolidado);

        // When & Then
        mockMvc.perform(get("/api/prediccion-rotacion/consolidado"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].idEmpleado").value(1L))
                .andExpect(jsonPath("$[1].riesgoPromedio").value(0.68));
    }

    @Test
    void listarPorRangoFechas_ShouldReturnPrediccionesByDateRange() throws Exception {
        // Given
        Long idEmpleado = 1L;
        String desde = "2025-01-01T00:00:00";
        String hasta = "2025-01-31T23:59:59";

        List<PrediccionRotacionDTO> predicciones = List.of(
                new PrediccionRotacionDTO(1L, 1L, "12345678", 1L, "Modelo v1.0", 0.75,
                                        LocalDateTime.of(2025, 1, 15, 10, 30), Map.of())
        );
        Page<PrediccionRotacionDTO> page = new PageImpl<>(predicciones, PageRequest.of(0, 10), predicciones.size());

        when(prediccionRotacionService.buscarPorRangoFechas(eq(idEmpleado), any(LocalDateTime.class),
                any(LocalDateTime.class), any(Pageable.class))).thenReturn(page);

        // When & Then
        mockMvc.perform(get("/api/prediccion-rotacion/empleado/{idEmpleado}/rango-fechas", idEmpleado)
                        .param("desde", desde)
                        .param("hasta", hasta))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content[0].idEmpleado").value(1L));
    }

    @Test
    void empleadosEnRiesgo_ShouldReturnHighRiskEmployees() throws Exception {
        // Given
        Double umbral = 0.8;
        List<PrediccionRotacionDTO> predicciones = List.of(
                new PrediccionRotacionDTO(2L, 2L, "87654321", 1L, "Modelo v1.0", 0.82,
                                        LocalDateTime.of(2025, 1, 16, 9, 15), Map.of()),
                new PrediccionRotacionDTO(4L, 4L, "11223344", 2L, "Modelo v2.0", 0.91,
                                        LocalDateTime.of(2025, 1, 17, 14, 20), Map.of())
        );
        Page<PrediccionRotacionDTO> page = new PageImpl<>(predicciones, PageRequest.of(0, 10), predicciones.size());

        when(prediccionRotacionService.empleadosEnRiesgo(eq(umbral), any(Pageable.class))).thenReturn(page);

        // When & Then
        mockMvc.perform(get("/api/prediccion-rotacion/riesgo")
                        .param("umbral", "0.8"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content[0].probabilidad").value(0.82))
                .andExpect(jsonPath("$.content[1].probabilidad").value(0.91));
    }

    @Test
    void distribucionPorModelo_ShouldReturnDistribution() throws Exception {
        // Given
        List<Map<String, Object>> distribucion = List.of(
                Map.of("idModelo", 1L, "nombreModelo", "Modelo v1.0", "totalPredicciones", 15, "promedioRiesgo", 0.73),
                Map.of("idModelo", 2L, "nombreModelo", "Modelo v2.0", "totalPredicciones", 12, "promedioRiesgo", 0.68)
        );

        when(prediccionRotacionService.distribucionPorModelo()).thenReturn(distribucion);

        // When & Then
        mockMvc.perform(get("/api/prediccion-rotacion/distribucion-modelo"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].nombreModelo").value("Modelo v1.0"))
                .andExpect(jsonPath("$[1].totalPredicciones").value(12));
    }

    @Test
    void obtenerExplicabilidad_ShouldReturnExplicability() throws Exception {
        // Given
        Long idPred = 1L;
        Map<String, Double> explicabilidad = Map.of(
                "antiguedad", 0.35,
                "salario", 0.40,
                "evaluacion", 0.25
        );

        when(prediccionRotacionService.obtenerExplicabilidad(idPred)).thenReturn(explicabilidad);

        // When & Then
        mockMvc.perform(get("/api/prediccion-rotacion/{idPred}/explicabilidad", idPred))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.antiguedad").value(0.35))
                .andExpect(jsonPath("$.salario").value(0.40))
                .andExpect(jsonPath("$.evaluacion").value(0.25));
    }

    @Test
    void actualizar_ShouldReturnUpdatedPrediccionRotacion() throws Exception {
        // Given
        Long id = 1L;
        PrediccionRotacionRequest request = new PrediccionRotacionRequest(
                1L,
                2L,
                0.80,
                LocalDateTime.of(2025, 1, 20, 15, 45),
                "{\"factores\":{\"antiguedad\":0.25,\"salario\":0.45,\"evaluacion\":0.30}}"
        );

        PrediccionRotacionDTO response = new PrediccionRotacionDTO(
                1L,
                1L,
                "12345678",
                2L,
                "Modelo Rotación v2.0",
                0.80,
                LocalDateTime.of(2025, 1, 20, 15, 45),
                Map.of("antiguedad", 0.25, "salario", 0.45, "evaluacion", 0.30)
        );

        when(prediccionRotacionService.actualizar(eq(id), any(PrediccionRotacionRequest.class))).thenReturn(response);

        // When & Then
        mockMvc.perform(put("/api/prediccion-rotacion/{id}", id)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.probabilidad").value(0.80))
                .andExpect(jsonPath("$.idModelo").value(2L))
                .andExpect(jsonPath("$.nombreModelo").value("Modelo Rotación v2.0"));
    }

    @Test
    void eliminar_ShouldReturnNoContent() throws Exception {
        // Given
        Long id = 1L;

        // When & Then
        mockMvc.perform(delete("/api/prediccion-rotacion/{id}", id)
                        .with(csrf()))
                .andExpect(status().isNoContent());
    }
}
