package org.example.apprrhh.modeloIA.adapters.in;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.apprrhh.TestSecurityConfig;
import org.example.apprrhh.modeloIA.application.ModeloIAService;
import org.example.apprrhh.modeloIA.application.dto.ModeloIADTO;
import org.example.apprrhh.modeloIA.application.dto.ModeloIAEstadisticasDTO;
import org.example.apprrhh.modeloIA.application.dto.ModeloIARequest;
import org.example.apprrhh.modeloIA.domain.TipoModelo;
import org.example.apprrhh.shared.infrastructure.PageableConfig;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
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

@WebMvcTest(ModeloIAController.class)
@WithMockUser(roles = "USER")
@Import(PageableConfig.class)
class ModeloIAControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ModeloIAService modeloIAService;
    @MockBean
    private org.example.apprrhh.LogSistema.application.LogSistemaService logSistemaService;

    @MockBean
    private org.example.apprrhh.notificacion.infrastructure.AlertingService alertingService;
    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void crear_ShouldReturnCreatedModeloIA() throws Exception {
        // Given
        ModeloIARequest request = new ModeloIARequest(
                "Modelo Predicción Rotación",
                "1.0.0",
                "CLASIFICACION",
                LocalDateTime.of(2025, 1, 15, 10, 0),
                Map.of("accuracy", 0.85, "f1_score", 0.82)
        );

        ModeloIADTO response = new ModeloIADTO(
                1L,
                "Modelo Predicción Rotación",
                "1.0.0",
                TipoModelo.CLASIFICACION,
                LocalDateTime.of(2025, 1, 15, 10, 0),
                Map.of("accuracy", 0.85, "f1_score", 0.82)
        );

        when(modeloIAService.crear(any(ModeloIARequest.class))).thenReturn(response);

        // When & Then
        mockMvc.perform(post("/api/modelo-ia")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.idModelo").value(1L))
                .andExpect(jsonPath("$.nombre").value("Modelo Predicción Rotación"))
                .andExpect(jsonPath("$.version").value("1.0.0"))
                .andExpect(jsonPath("$.tipo").value("CLASIFICACION"));
    }

    @Test
    void rollback_ShouldReturnRolledBackModel() throws Exception {
        // Given
        String nombre = "Modelo Predicción Rotación";
        String version = "1.0.0";
        ModeloIADTO response = new ModeloIADTO(
                1L,
                nombre,
                version,
                TipoModelo.CLASIFICACION,
                LocalDateTime.of(2025, 1, 15, 10, 0),
                Map.of("accuracy", 0.85)
        );

        when(modeloIAService.rollbackVersion(nombre, version)).thenReturn(response);

        // When & Then
        mockMvc.perform(post("/api/modelo-ia/{nombre}/rollback/{version}", nombre, version)
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre").value(nombre))
                .andExpect(jsonPath("$.version").value(version));
    }

    @Test
    void listar_ShouldReturnPageOfModelosIA() throws Exception {
        // Given
        List<ModeloIADTO> modelos = List.of(
                new ModeloIADTO(1L, "Modelo 1", "1.0.0", TipoModelo.CLASIFICACION,
                               LocalDateTime.of(2025, 1, 15, 10, 0), Map.of("accuracy", 0.85)),
                new ModeloIADTO(2L, "Modelo 2", "1.0.0", TipoModelo.RANKING,
                               LocalDateTime.of(2025, 1, 15, 11, 0), Map.of("ndcg", 0.90))
        );
        Page<ModeloIADTO> page = new PageImpl<>(modelos, PageRequest.of(0, 10), modelos.size());

        when(modeloIAService.listar(any(Pageable.class))).thenReturn(page);

        // When & Then
        mockMvc.perform(get("/api/modelo-ia"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content[0].idModelo").value(1L))
                .andExpect(jsonPath("$.content[1].tipo").value("RANKING"));
    }

    @Test
    void obtenerPorId_ShouldReturnModeloIA() throws Exception {
        // Given
        Long id = 1L;
        ModeloIADTO response = new ModeloIADTO(
                id,
                "Modelo Test",
                "1.0.0",
                TipoModelo.OPTIMIZACION,
                LocalDateTime.of(2025, 1, 15, 10, 0),
                Map.of("mse", 0.05)
        );

        when(modeloIAService.buscarPorId(id)).thenReturn(response);

        // When & Then
        mockMvc.perform(get("/api/modelo-ia/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idModelo").value(1L))
                .andExpect(jsonPath("$.tipo").value("OPTIMIZACION"));
    }

    @Test
    void actualizar_ShouldReturnUpdatedModeloIA() throws Exception {
        // Given
        Long id = 1L;
        ModeloIARequest request = new ModeloIARequest(
                "Modelo Actualizado",
                "2.0.0",
                "CLASIFICACION",
                LocalDateTime.of(2025, 1, 16, 10, 0),
                Map.of("accuracy", 0.90, "f1_score", 0.88)
        );

        ModeloIADTO response = new ModeloIADTO(
                1L,
                "Modelo Actualizado",
                "2.0.0",
                TipoModelo.CLASIFICACION,
                LocalDateTime.of(2025, 1, 16, 10, 0),
                Map.of("accuracy", 0.90, "f1_score", 0.88)
        );

        when(modeloIAService.actualizar(eq(id), any(ModeloIARequest.class))).thenReturn(response);

        // When & Then
        mockMvc.perform(put("/api/modelo-ia/{id}", id)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.version").value("2.0.0"))
                .andExpect(jsonPath("$.nombre").value("Modelo Actualizado"));
    }

    @Test
    void eliminar_ShouldReturnNoContent() throws Exception {
        // Given
        Long id = 1L;

        // When & Then
        mockMvc.perform(delete("/api/modelo-ia/{id}", id)
                        .with(csrf()))
                .andExpect(status().isNoContent());
    }

    @Test
    void buscarPorTipo_ShouldReturnPageOfModelosByType() throws Exception {
        // Given
        String tipo = "CLASIFICACION";
        List<ModeloIADTO> modelos = List.of(
                new ModeloIADTO(1L, "Modelo Clasificación", "1.0.0", TipoModelo.CLASIFICACION,
                               LocalDateTime.of(2025, 1, 15, 10, 0), Map.of("accuracy", 0.85))
        );
        Page<ModeloIADTO> page = new PageImpl<>(modelos, PageRequest.of(0, 10), modelos.size());

        when(modeloIAService.buscarPorTipo(eq(TipoModelo.CLASIFICACION), any(Pageable.class))).thenReturn(page);

        // When & Then
        mockMvc.perform(get("/api/modelo-ia/tipo/{tipo}", tipo))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content[0].tipo").value("CLASIFICACION"));
    }

    @Test
    void listarVersiones_ShouldReturnListOfVersions() throws Exception {
        // Given
        String nombre = "Modelo Test";
        List<ModeloIADTO> versiones = List.of(
                new ModeloIADTO(1L, nombre, "1.0.0", TipoModelo.CLASIFICACION,
                               LocalDateTime.of(2025, 1, 15, 10, 0), Map.of("accuracy", 0.85)),
                new ModeloIADTO(2L, nombre, "2.0.0", TipoModelo.CLASIFICACION,
                               LocalDateTime.of(2025, 1, 16, 10, 0), Map.of("accuracy", 0.90))
        );

        when(modeloIAService.obtenerVersionesPorNombre(nombre)).thenReturn(versiones);

        // When & Then
        mockMvc.perform(get("/api/modelo-ia/{nombre}/versiones", nombre))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].version").value("1.0.0"))
                .andExpect(jsonPath("$[1].version").value("2.0.0"));
    }

    @Test
    void estadisticas_ShouldReturnStatistics() throws Exception {
        // Given
        List<ModeloIAEstadisticasDTO> estadisticas = List.of(
                new ModeloIAEstadisticasDTO(TipoModelo.CLASIFICACION, 5L, 0.85, 0.82),
                new ModeloIAEstadisticasDTO(TipoModelo.RANKING, 3L, 0.90, 0.88)
        );

        when(modeloIAService.obtenerEstadisticas()).thenReturn(estadisticas);

        // When & Then
        mockMvc.perform(get("/api/modelo-ia/estadisticas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].tipo").value("CLASIFICACION"))
                .andExpect(jsonPath("$[0].totalModelos").value(5L));
    }

    @Test
    void listarRecientes_ShouldReturnRecentModelos() throws Exception {
        // Given
        List<ModeloIADTO> modelos = List.of(
                new ModeloIADTO(1L, "Modelo Reciente", "1.0.0", TipoModelo.CLASIFICACION,
                               LocalDateTime.of(2025, 1, 15, 10, 0), Map.of("accuracy", 0.85))
        );
        Page<ModeloIADTO> page = new PageImpl<>(modelos, PageRequest.of(0, 10), modelos.size());

        when(modeloIAService.listarRecientes(any(Pageable.class))).thenReturn(page);

        // When & Then
        mockMvc.perform(get("/api/modelo-ia/recientes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content[0].nombre").value("Modelo Reciente"));
    }
}
