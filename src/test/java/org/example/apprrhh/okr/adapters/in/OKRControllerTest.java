package org.example.apprrhh.okr.adapters.in;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.apprrhh.okr.application.OKRService;
import org.example.apprrhh.okr.application.dto.*;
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
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(OKRController.class)
@WithMockUser(roles = "USER")
class OKRControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private OKRService okrService;
    @MockBean
    private org.example.apprrhh.LogSistema.application.LogSistemaService logSistemaService;

    @MockBean
    private org.example.apprrhh.notificacion.infrastructure.AlertingService alertingService;
    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void crear_ShouldReturnCreatedOKR() throws Exception {
        // Given
        OKRRequest request = new OKRRequest(
                1L,
                "Aumentar la satisfacción del cliente",
                85.0,
                78.5,
                "Objetivo alcanzado parcialmente en el primer trimestre"
        );

        OKRDTO response = new OKRDTO(
                1L,
                1L,
                "Aumentar la satisfacción del cliente",
                "Porcentaje de satisfacción",
                85.0,
                78.5,
                "Objetivo alcanzado parcialmente en el primer trimestre"
        );

        when(okrService.crear(any(OKRRequest.class))).thenReturn(response);

        // When & Then
        mockMvc.perform(post("/api/okr")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idOkr").value(1L))
                .andExpect(jsonPath("$.objetivo").value("Aumentar la satisfacción del cliente"))
                .andExpect(jsonPath("$.meta").value(85.0))
                .andExpect(jsonPath("$.resultado").value(78.5));
    }

    @Test
    void obtener_ShouldReturnOKR() throws Exception {
        // Given
        Long id = 1L;
        OKRDTO response = new OKRDTO(
                1L,
                1L,
                "Reducir tiempo de respuesta",
                "Tiempo promedio en minutos",
                5.0,
                4.2,
                "Objetivo superado"
        );

        when(okrService.obtener(id)).thenReturn(response);

        // When & Then
        mockMvc.perform(get("/api/okr/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idOkr").value(1L))
                .andExpect(jsonPath("$.objetivo").value("Reducir tiempo de respuesta"))
                .andExpect(jsonPath("$.resultado").value(4.2));
    }

    @Test
    void listarPorEvaluacion_ShouldReturnPageOfOKRs() throws Exception {
        // Given
        Long idEvaluacion = 1L;
        List<OKRDTO> okrs = List.of(
                new OKRDTO(1L, 1L, "Objetivo 1", "KPI 1", 100.0, 95.0, "Comentario 1"),
                new OKRDTO(2L, 1L, "Objetivo 2", "KPI 2", 80.0, 85.0, "Comentario 2")
        );
        Page<OKRDTO> page = new PageImpl<>(okrs, PageRequest.of(0, 10), okrs.size());

        when(okrService.listarPorEvaluacion(eq(idEvaluacion), any(Pageable.class))).thenReturn(page);

        // When & Then
        mockMvc.perform(get("/api/okr/evaluacion/{idEvaluacion}", idEvaluacion))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content[0].objetivo").value("Objetivo 1"))
                .andExpect(jsonPath("$.content[1].resultado").value(85.0));
    }

    @Test
    void actualizar_ShouldReturnUpdatedOKR() throws Exception {
        // Given
        Long id = 1L;
        OKRRequest request = new OKRRequest(
                1L,
                "Objetivo actualizado",
                90.0,
                92.0,
                "Comentario actualizado"
        );

        OKRDTO response = new OKRDTO(
                1L,
                1L,
                "Objetivo actualizado",
                "KPI actualizado",
                90.0,
                92.0,
                "Comentario actualizado"
        );

        when(okrService.actualizar(eq(id), any(OKRRequest.class))).thenReturn(response);

        // When & Then
        mockMvc.perform(put("/api/okr/{id}", id)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.objetivo").value("Objetivo actualizado"))
                .andExpect(jsonPath("$.meta").value(90.0))
                .andExpect(jsonPath("$.resultado").value(92.0));
    }

    @Test
    void eliminar_ShouldReturnNoContent() throws Exception {
        // Given
        Long id = 1L;

        // When & Then
        mockMvc.perform(delete("/api/okr/{id}", id)
                        .with(csrf()))
                .andExpect(status().isNoContent());
    }

    @Test
    void cumplimientoPromedio_ShouldReturnCumplimientoDTO() throws Exception {
        // Given
        Long idEvaluacion = 1L;
        OKRCumplimientoDTO response = new OKRCumplimientoDTO(
                1L,
                87.5,
                4L
        );

        when(okrService.cumplimientoPromedioPorEvaluacion(idEvaluacion)).thenReturn(response);

        // When & Then
        mockMvc.perform(get("/api/okr/analitica/cumplimiento/evaluacion/{idEvaluacion}", idEvaluacion))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idEvaluacion").value(1L))
                .andExpect(jsonPath("$.cumplimientoPromedio").value(87.5))
                .andExpect(jsonPath("$.totalOkrs").value(4L));
    }

    @Test
    void rankingPorPeriodo_ShouldReturnRankingPage() throws Exception {
        // Given
        String periodo = "2025-Q1";
        List<OKRRankingDTO> ranking = List.of(
                new OKRRankingDTO(1L, "Empleado 1", 95.0, 1L),
                new OKRRankingDTO(2L, "Empleado 2", 88.0, 2L)
        );
        Page<OKRRankingDTO> page = new PageImpl<>(ranking, PageRequest.of(0, 10), ranking.size());

        when(okrService.rankingPorPeriodo(eq(periodo), any(Pageable.class))).thenReturn(page);

        // When & Then
        mockMvc.perform(get("/api/okr/analitica/ranking")
                        .param("periodo", periodo))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content[0].idEmpleado").value(1L))
                .andExpect(jsonPath("$.content[1].cumplimientoPromedio").value(88.0));
    }

    @Test
    void obtenerTodos_ShouldReturnPageOfAllOKRs() throws Exception {
        // Given
        List<OKRDTO> okrs = List.of(
                new OKRDTO(1L, 1L, "Objetivo Global 1", "KPI 1", 100.0, 95.0, "Comentario 1"),
                new OKRDTO(2L, 2L, "Objetivo Global 2", "KPI 2", 80.0, 85.0, "Comentario 2")
        );
        Page<OKRDTO> page = new PageImpl<>(okrs, PageRequest.of(0, 10), okrs.size());

        when(okrService.findAll(any(Pageable.class))).thenReturn(page);

        // When & Then
        mockMvc.perform(get("/api/okr"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content[0].objetivo").value("Objetivo Global 1"))
                .andExpect(jsonPath("$.content[1].idEvaluacion").value(2L));
    }

    @Test
    void dashboardResumen_ShouldReturnDashboardSummary() throws Exception {
        // Given
        String desde = "2025-01-01";
        String hasta = "2025-12-31";
        List<OKRDashboardResumenDTO> resumen = List.of(
                new OKRDashboardResumenDTO("Q1-2025", 8L, 92.5, 7L),
                new OKRDashboardResumenDTO("Q2-2025", 6L, 85.0, 5L)
        );
        Page<OKRDashboardResumenDTO> page = new PageImpl<>(resumen, PageRequest.of(0, 10), resumen.size());

        when(okrService.resumenDashboard(eq(desde), eq(hasta), any(Pageable.class))).thenReturn(page);

        // When & Then
        mockMvc.perform(get("/api/okr/dashboard/resumen")
                        .param("desde", desde)
                        .param("hasta", hasta))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content[0].cumplimientoPromedio").value(92.5))
                .andExpect(jsonPath("$.content[1].evaluacionesInvolucradas").value(5L));
    }
}
