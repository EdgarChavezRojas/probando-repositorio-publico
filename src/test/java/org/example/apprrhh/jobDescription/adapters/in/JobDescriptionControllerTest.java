package org.example.apprrhh.jobDescription.adapters.in;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.apprrhh.jobDescription.application.JobDescriptionService;
import org.example.apprrhh.jobDescription.application.dto.JobDescriptionDTO;
import org.example.apprrhh.jobDescription.application.dto.JobDescriptionRequest;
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
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(JobDescriptionController.class)
class JobDescriptionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private JobDescriptionService service;
    @MockBean
    private org.example.apprrhh.LogSistema.application.LogSistemaService logSistemaService;

    @MockBean
    private org.example.apprrhh.notificacion.infrastructure.AlertingService alertingService;
    @Autowired
    private ObjectMapper objectMapper;

    private JobDescriptionRequest jobDescriptionRequest;
    private JobDescriptionDTO jobDescriptionDTO;

    @BeforeEach
    void setUp() {
        jobDescriptionRequest = new JobDescriptionRequest(
                1L,
                "Desarrollador Java Senior con experiencia en Spring Boot y microservicios..."
        );

        jobDescriptionDTO = new JobDescriptionDTO(
                1L,
                1L,
                "Desarrollador Java Senior con experiencia en Spring Boot y microservicios...",
                LocalDate.of(2024, 1, 15)
        );
    }

    @Test
    @WithMockUser(roles = "USER")
    void testCrear() throws Exception {
        when(service.crear(any(JobDescriptionRequest.class), eq(null))).thenReturn(jobDescriptionDTO);

        mockMvc.perform(post("/api/job-description")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(jobDescriptionRequest)))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.idJobDescription").value(1L))
                .andExpect(jsonPath("$.idVacante").value(1L))
                .andExpect(jsonPath("$.texto").value("Desarrollador Java Senior con experiencia en Spring Boot y microservicios..."));

        verify(service).crear(any(JobDescriptionRequest.class), eq(null));
    }

    @Test
    @WithMockUser(roles = "USER")
    void testCrearConModelo() throws Exception {
        when(service.crear(any(JobDescriptionRequest.class), eq("gpt-4"))).thenReturn(jobDescriptionDTO);

        mockMvc.perform(post("/api/job-description")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(jobDescriptionRequest))
                        .param("modelo", "gpt-4"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.idJobDescription").value(1L));

        verify(service).crear(any(JobDescriptionRequest.class), eq("gpt-4"));
    }

    @Test
    @WithMockUser(roles = "USER")
    void testObtener() throws Exception {
        when(service.obtener(1L)).thenReturn(jobDescriptionDTO);

        mockMvc.perform(get("/api/job-description/1")
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.idJobDescription").value(1L))
                .andExpect(jsonPath("$.idVacante").value(1L));

        verify(service).obtener(1L);
    }

    @Test
    @WithMockUser(roles = "USER")
    void testListarPorVacante() throws Exception {
        when(service.listarPorVacante(1L)).thenReturn(List.of(jobDescriptionDTO));

        mockMvc.perform(get("/api/job-description/vacante/1")
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].idVacante").value(1L));

        verify(service).listarPorVacante(1L);
    }

    @Test
    @WithMockUser(roles = "USER")
    void testActualizar() throws Exception {
        when(service.actualizar(eq(1L), any(JobDescriptionRequest.class), eq(null))).thenReturn(jobDescriptionDTO);

        mockMvc.perform(put("/api/job-description/1")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(jobDescriptionRequest)))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.idJobDescription").value(1L));

        verify(service).actualizar(eq(1L), any(JobDescriptionRequest.class), eq(null));
    }

    @Test
    @WithMockUser(roles = "USER")
    void testEliminar() throws Exception {
        doNothing().when(service).eliminar(1L);

        mockMvc.perform(delete("/api/job-description/1")
                        .with(csrf()))
                .andExpect(status().isNoContent());

        verify(service).eliminar(1L);
    }

    @Test
    @WithMockUser(roles = "USER")
    void testListarPaginado() throws Exception {
        Pageable pageable = PageRequest.of(0, 10);
        Page<JobDescriptionDTO> page = new PageImpl<>(List.of(jobDescriptionDTO), pageable, 1);

        when(service.listarPaginado(any(Pageable.class))).thenReturn(page);

        mockMvc.perform(get("/api/job-description/page")
                        .with(csrf())
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.totalElements").value(1));

        verify(service).listarPaginado(any(Pageable.class));
    }

    @Test
    @WithMockUser(roles = "USER")
    void testBuscarPorFechas() throws Exception {
        Pageable pageable = PageRequest.of(0, 10);
        Page<JobDescriptionDTO> page = new PageImpl<>(List.of(jobDescriptionDTO), pageable, 1);
        LocalDate desde = LocalDate.of(2024, 1, 1);
        LocalDate hasta = LocalDate.of(2024, 12, 31);

        when(service.buscarPorFechas(eq(desde), eq(hasta), any(Pageable.class))).thenReturn(page);

        mockMvc.perform(get("/api/job-description/fechas")
                        .with(csrf())
                        .param("desde", "2024-01-01")
                        .param("hasta", "2024-12-31")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.totalElements").value(1));

        verify(service).buscarPorFechas(eq(desde), eq(hasta), any(Pageable.class));
    }
}
