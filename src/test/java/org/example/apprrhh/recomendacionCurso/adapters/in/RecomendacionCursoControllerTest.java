package org.example.apprrhh.recomendacionCurso.adapters.in;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.apprrhh.recomendacionCurso.application.RecomendacionCursoService;
import org.example.apprrhh.recomendacionCurso.application.dto.CursoDuracionDTO;
import org.example.apprrhh.recomendacionCurso.application.dto.RecomendacionCursoDTO;
import org.example.apprrhh.recomendacionCurso.application.dto.RecomendacionCursoRequest;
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

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(RecomendacionCursoController.class)
@WithMockUser(username = "admin", roles = {"ADMIN"})
class RecomendacionCursoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private RecomendacionCursoService service;
    @MockBean
    private org.example.apprrhh.LogSistema.application.LogSistemaService logSistemaService;
    @MockBean
    private org.example.apprrhh.notificacion.infrastructure.AlertingService alertingService;
    @Autowired
    private ObjectMapper objectMapper;

    private RecomendacionCursoDTO recomendacionDTO;
    private RecomendacionCursoRequest recomendacionRequest;
    private Page<RecomendacionCursoDTO> recomendacionPage;
    private List<CursoDuracionDTO> cursoDuracionList;

    @BeforeEach
    void setUp() {
        recomendacionDTO = new RecomendacionCursoDTO(
                1L, 1L, 1L, "Curso Java", 40, 0.85, LocalDate.now(), 1L, true
        );

        recomendacionRequest = new RecomendacionCursoRequest(
                1L, 1L, 1L, 0.85, LocalDate.now()
        );

        recomendacionPage = new PageImpl<>(Arrays.asList(recomendacionDTO));

        cursoDuracionList = Arrays.asList(
                new CursoDuracionDTO(1L, "Curso Java", 40),
                new CursoDuracionDTO(2L, "Curso Python", 30)
        );
    }

    @Test
    void testCrear() throws Exception {
        when(service.crear(any(RecomendacionCursoRequest.class))).thenReturn(recomendacionDTO);

        mockMvc.perform(post("/api/recomendaciones")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(recomendacionRequest)))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.idRec").value(1))
                .andExpect(jsonPath("$.idEmpleado").value(1))
                .andExpect(jsonPath("$.idCurso").value(1))
                .andExpect(jsonPath("$.nombreCurso").value("Curso Java"))
                .andExpect(jsonPath("$.score").value(0.85));

        verify(service).crear(any(RecomendacionCursoRequest.class));
    }

    @Test
    void testRecomendar() throws Exception {
        when(service.recomendar(any(RecomendacionCursoRequest.class))).thenReturn(recomendacionDTO);

        mockMvc.perform(post("/api/recomendaciones/recomendar")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(recomendacionRequest)))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.idRec").value(1))
                .andExpect(jsonPath("$.nombreCurso").value("Curso Java"));

        verify(service).recomendar(any(RecomendacionCursoRequest.class));
    }

    @Test
    void testActualizar() throws Exception {
        when(service.actualizar(eq(1L), any(RecomendacionCursoRequest.class))).thenReturn(recomendacionDTO);

        mockMvc.perform(put("/api/recomendaciones/1")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(recomendacionRequest)))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.idRec").value(1));

        verify(service).actualizar(eq(1L), any(RecomendacionCursoRequest.class));
    }

    @Test
    void testEliminar() throws Exception {
        doNothing().when(service).eliminar(1L);

        mockMvc.perform(delete("/api/recomendaciones/1")
                        .with(csrf()))
                .andExpect(status().isNoContent());

        verify(service).eliminar(1L);
    }

    @Test
    void testListar() throws Exception {
        when(service.listar(any(Pageable.class))).thenReturn(recomendacionPage);

        mockMvc.perform(get("/api/recomendaciones")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.content[0].idRec").value(1));

        verify(service).listar(any(Pageable.class));
    }

    @Test
    void testListarPorEmpleado() throws Exception {
        when(service.listarPorEmpleado(eq(1L), any(Pageable.class))).thenReturn(recomendacionPage);

        mockMvc.perform(get("/api/recomendaciones/empleado/1")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.content[0].idRec").value(1));

        verify(service).listarPorEmpleado(eq(1L), any(Pageable.class));
    }

    @Test
    void testListarPorCurso() throws Exception {
        when(service.listarPorCurso(eq(1L), any(Pageable.class))).thenReturn(recomendacionPage);

        mockMvc.perform(get("/api/recomendaciones/curso/1")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.content[0].idRec").value(1));

        verify(service).listarPorCurso(eq(1L), any(Pageable.class));
    }

    @Test
    void testListarPorModelo() throws Exception {
        when(service.listarPorModelo(eq(1L), any(Pageable.class))).thenReturn(recomendacionPage);

        mockMvc.perform(get("/api/recomendaciones/modelo/1")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.content[0].idRec").value(1));

        verify(service).listarPorModelo(eq(1L), any(Pageable.class));
    }

    @Test
    void testTopCursosPorDuracion() throws Exception {
        when(service.topCursosPorDuracion()).thenReturn(cursoDuracionList);

        mockMvc.perform(get("/api/recomendaciones/top-cursos"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$[0].idCurso").value(1))
                .andExpect(jsonPath("$[0].nombre").value("Curso Java"))
                .andExpect(jsonPath("$[1].idCurso").value(2))
                .andExpect(jsonPath("$[1].nombre").value("Curso Python"));

        verify(service).topCursosPorDuracion();
    }

    @Test
    void testDecision() throws Exception {
        when(service.actualizarDecision(eq(1L), eq(true))).thenReturn(recomendacionDTO);

        mockMvc.perform(patch("/api/recomendaciones/1/decision")
                        .with(csrf())
                        .param("aceptada", "true"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.idRec").value(1));

        verify(service).actualizarDecision(eq(1L), eq(true));
    }

    @Test
    void testPorDuracion() throws Exception {
        when(service.filtrarPorDuracion(eq(1), eq(8), any(Pageable.class))).thenReturn(recomendacionPage);

        mockMvc.perform(get("/api/recomendaciones/duracion")
                        .param("min", "1")
                        .param("max", "8")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.content[0].idRec").value(1));

        verify(service).filtrarPorDuracion(eq(1), eq(8), any(Pageable.class));
    }

    @Test
    void testPorPeriodo() throws Exception {
        LocalDate desde = LocalDate.of(2024, 1, 1);
        LocalDate hasta = LocalDate.of(2024, 12, 31);
        when(service.filtrarPorPeriodo(eq(desde), eq(hasta), any(Pageable.class))).thenReturn(recomendacionPage);

        mockMvc.perform(get("/api/recomendaciones/periodo")
                        .param("desde", "2024-01-01")
                        .param("hasta", "2024-12-31")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.content[0].idRec").value(1));

        verify(service).filtrarPorPeriodo(eq(desde), eq(hasta), any(Pageable.class));
    }

    @Test
    void testAceptadas() throws Exception {
        when(service.recomendacionesAceptadas(eq(1L), any(Pageable.class))).thenReturn(recomendacionPage);

        mockMvc.perform(get("/api/recomendaciones/aceptadas/1")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.content[0].idRec").value(1));

        verify(service).recomendacionesAceptadas(eq(1L), any(Pageable.class));
    }

    @Test
    void testRechazadas() throws Exception {
        when(service.recomendacionesRechazadas(any(Pageable.class))).thenReturn(recomendacionPage);

        mockMvc.perform(get("/api/recomendaciones/rechazadas")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.content[0].idRec").value(1));

        verify(service).recomendacionesRechazadas(any(Pageable.class));
    }
}
