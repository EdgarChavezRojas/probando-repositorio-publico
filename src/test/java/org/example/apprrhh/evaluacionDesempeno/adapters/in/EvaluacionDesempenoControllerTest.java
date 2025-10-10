package org.example.apprrhh.evaluacionDesempeno.adapters.in;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.apprrhh.evaluacionDesempeno.application.EvaluacionDesempenoService;
import org.example.apprrhh.evaluacionDesempeno.application.dto.ConsolidadoEvaluacionDTO;
import org.example.apprrhh.evaluacionDesempeno.application.dto.EvaluacionDesempenoDTO;
import org.example.apprrhh.evaluacionDesempeno.application.dto.EvaluacionDesempenoRequest;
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
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(EvaluacionDesempenoController.class)
class EvaluacionDesempenoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private EvaluacionDesempenoService service;
    @MockBean
    private org.example.apprrhh.LogSistema.application.LogSistemaService logSistemaService;

    @MockBean
    private org.example.apprrhh.notificacion.infrastructure.AlertingService alertingService;
    @Autowired
    private ObjectMapper objectMapper;

    private EvaluacionDesempenoRequest evaluacionRequest;
    private EvaluacionDesempenoDTO evaluacionDTO;
    private ConsolidadoEvaluacionDTO consolidadoDTO;

    @BeforeEach
    void setUp() {
        evaluacionRequest = new EvaluacionDesempenoRequest(
                1L,
                "2024-Q1",
                85.5,
                "Excelente desempeño durante el trimestre"
        );

        evaluacionDTO = new EvaluacionDesempenoDTO(
                1L,
                1L,
                "2024-Q1",
                85.5,
                "Excelente desempeño durante el trimestre"
        );

        consolidadoDTO = new ConsolidadoEvaluacionDTO(
                1L,
                "12345678",
                85.5,
                3L,
                "Último comentario de evaluación"
        );
    }

    @Test
    @WithMockUser(roles = "USER")
    void testCrear() throws Exception {
        when(service.crear(any(EvaluacionDesempenoRequest.class))).thenReturn(evaluacionDTO);

        mockMvc.perform(post("/api/evaluacion-desempeno")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(evaluacionRequest)))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.idEvaluacion").value(1L))
                .andExpect(jsonPath("$.idEmpleado").value(1L))
                .andExpect(jsonPath("$.periodo").value("2024-Q1"))
                .andExpect(jsonPath("$.puntajeTotal").value(85.5))
                .andExpect(jsonPath("$.comentarios").value("Excelente desempeño durante el trimestre"));

        verify(service).crear(any(EvaluacionDesempenoRequest.class));
    }

    @Test
    @WithMockUser(roles = "USER")
    void testActualizar() throws Exception {
        when(service.actualizar(eq(1L), any(EvaluacionDesempenoRequest.class))).thenReturn(evaluacionDTO);

        mockMvc.perform(put("/api/evaluacion-desempeno/1")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(evaluacionRequest)))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.idEvaluacion").value(1L))
                .andExpect(jsonPath("$.puntajeTotal").value(85.5));

        verify(service).actualizar(eq(1L), any(EvaluacionDesempenoRequest.class));
    }

    @Test
    @WithMockUser(roles = "USER")
    void testEliminar() throws Exception {
        doNothing().when(service).eliminar(1L);

        mockMvc.perform(delete("/api/evaluacion-desempeno/1")
                        .with(csrf()))
                .andExpect(status().isNoContent());

        verify(service).eliminar(1L);
    }

    @Test
    @WithMockUser(roles = "USER")
    void testObtenerPorId() throws Exception {
        when(service.findById(1L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/evaluacion-desempeno/1")
                        .with(csrf()))
                .andExpect(status().isNoContent());

        verify(service).findById(1L);
    }

    @Test
    @WithMockUser(roles = "USER")
    void testListar() throws Exception {
        Pageable pageable = PageRequest.of(0, 10);
        Page<EvaluacionDesempenoDTO> page = new PageImpl<>(List.of(evaluacionDTO), pageable, 1);

        when(service.listar(any(Pageable.class))).thenReturn(page);

        mockMvc.perform(get("/api/evaluacion-desempeno")
                        .with(csrf())
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content[0].idEvaluacion").value(1L))
                .andExpect(jsonPath("$.totalElements").value(1));

        verify(service).listar(any(Pageable.class));
    }

    @Test
    @WithMockUser(roles = "USER")
    void testListarPorEmpleado() throws Exception {
        Pageable pageable = PageRequest.of(0, 10);
        Page<EvaluacionDesempenoDTO> page = new PageImpl<>(List.of(evaluacionDTO), pageable, 1);

        when(service.listarPorEmpleado(eq(1L), any(Pageable.class))).thenReturn(page);

        mockMvc.perform(get("/api/evaluacion-desempeno/empleado/1")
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
        Page<EvaluacionDesempenoDTO> page = new PageImpl<>(List.of(evaluacionDTO), pageable, 1);

        when(service.listarPorPeriodo(eq("2024-Q1"), any(Pageable.class))).thenReturn(page);

        mockMvc.perform(get("/api/evaluacion-desempeno/periodo/2024-Q1")
                        .with(csrf())
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content[0].periodo").value("2024-Q1"))
                .andExpect(jsonPath("$.totalElements").value(1));

        verify(service).listarPorPeriodo(eq("2024-Q1"), any(Pageable.class));
    }

    @Test
    @WithMockUser(roles = "USER")
    void testObtenerConsolidado() throws Exception {
        when(service.obtenerConsolidado()).thenReturn(List.of(consolidadoDTO));

        mockMvc.perform(get("/api/evaluacion-desempeno/consolidado")
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].idEmpleado").value(1L))
                .andExpect(jsonPath("$[0].promedioPuntaje").value(85.5))
                .andExpect(jsonPath("$[0].totalEvaluaciones").value(3));

        verify(service).obtenerConsolidado();
    }

    @Test
    @WithMockUser(roles = "USER")
    void testExportarConsolidadoPdf() throws Exception {
        byte[] pdfBytes = "PDF content".getBytes();

        when(service.exportarConsolidadoPdf()).thenReturn(pdfBytes);

        mockMvc.perform(get("/api/evaluacion-desempeno/consolidado/export/pdf")
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Type", "application/pdf"))
                .andExpect(header().string("Content-Disposition", "attachment; filename=consolidado_evaluaciones.pdf"))
                .andExpect(content().bytes(pdfBytes));

        verify(service).exportarConsolidadoPdf();
    }
}
