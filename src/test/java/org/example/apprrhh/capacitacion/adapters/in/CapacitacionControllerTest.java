package org.example.apprrhh.capacitacion.adapters.in;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.apprrhh.capacitacion.application.CapacitacionService;
import org.example.apprrhh.capacitacion.application.dto.CapacitacionDTO;
import org.example.apprrhh.capacitacion.application.dto.CapacitacionRequest;
import org.example.apprrhh.capacitacion.application.dto.ConsolidadoCapacitacionDTO;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(CapacitacionController.class)
@WithMockUser(authorities = {"ROLE_USER"})
class CapacitacionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private CapacitacionService service;
    @MockBean
    private org.example.apprrhh.LogSistema.application.LogSistemaService logSistemaService;

    @MockBean
    private org.example.apprrhh.notificacion.infrastructure.AlertingService alertingService;
    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void testCrear() throws Exception {
        CapacitacionRequest request = new CapacitacionRequest(1L, 1L, LocalDate.now(), "Excelente", true);
        CapacitacionDTO response = new CapacitacionDTO(1L, 1L, "12345678", 1L, "Curso Java", LocalDate.now(), 95.5, true);

        when(service.crear(any(CapacitacionRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/capacitacion")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idCapacitacion").value(1L))
                .andExpect(jsonPath("$.idEmpleado").value(1L))
                .andExpect(jsonPath("$.tituloCurso").value("Curso Java"))
                .andExpect(jsonPath("$.certificado").value(true));
    }

    @Test
    void testActualizar() throws Exception {
        CapacitacionRequest request = new CapacitacionRequest(1L, 1L, LocalDate.now(), "Muy bueno", true);
        CapacitacionDTO response = new CapacitacionDTO(1L, 1L, "12345678", 1L, "Curso Java", LocalDate.now(), 88.0, true);

        when(service.actualizar(eq(1L), any(CapacitacionRequest.class))).thenReturn(response);

        mockMvc.perform(put("/api/capacitacion/1")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idCapacitacion").value(1L))
                .andExpect(jsonPath("$.resultado").value(88.0));
    }

    @Test
    void testEliminar() throws Exception {
        mockMvc.perform(delete("/api/capacitacion/1")
                .with(csrf()))
                .andExpect(status().isOk());
    }

    @Test
    void testListar() throws Exception {
        List<CapacitacionDTO> capacitaciones = Arrays.asList(
                new CapacitacionDTO(1L, 1L, "12345678", 1L, "Curso Java", LocalDate.now(), 95.5, true),
                new CapacitacionDTO(2L, 2L, "87654321", 2L, "Curso Python", LocalDate.now(), 90.0, true)
        );
        Page<CapacitacionDTO> page = new PageImpl<>(capacitaciones);

        when(service.listar(any(PageRequest.class))).thenReturn(page);

        mockMvc.perform(get("/api/capacitacion")
                .param("page", "0")
                .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content[0].idCapacitacion").value(1L))
                .andExpect(jsonPath("$.content[1].tituloCurso").value("Curso Python"));
    }

    @Test
    void testListarPorEmpleado() throws Exception {
        List<CapacitacionDTO> capacitaciones = List.of(
                new CapacitacionDTO(1L, 1L, "12345678", 1L, "Curso Java", LocalDate.now(), 95.5, true)
        );
        Page<CapacitacionDTO> page = new PageImpl<>(capacitaciones);

        when(service.listarPorEmpleado(eq(1L), any(PageRequest.class))).thenReturn(page);

        mockMvc.perform(get("/api/capacitacion/empleado/1")
                .param("page", "0")
                .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content[0].idEmpleado").value(1L));
    }

    @Test
    void testListarPorCurso() throws Exception {
        List<CapacitacionDTO> capacitaciones = List.of(
                new CapacitacionDTO(1L, 1L, "12345678", 1L, "Curso Java", LocalDate.now(), 95.5, true)
        );
        Page<CapacitacionDTO> page = new PageImpl<>(capacitaciones);

        when(service.listarPorCurso(eq(1L), any(PageRequest.class))).thenReturn(page);

        mockMvc.perform(get("/api/capacitacion/curso/1")
                .param("page", "0")
                .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content[0].idCurso").value(1L));
    }

    @Test
    void testListarPorFecha() throws Exception {
        List<CapacitacionDTO> capacitaciones = List.of(
                new CapacitacionDTO(1L, 1L, "12345678", 1L, "Curso Java", LocalDate.now(), 95.5, true)
        );
        Page<CapacitacionDTO> page = new PageImpl<>(capacitaciones);

        when(service.listarPorFecha(any(LocalDate.class), any(LocalDate.class), any(PageRequest.class))).thenReturn(page);

        mockMvc.perform(get("/api/capacitacion/fecha")
                .param("desde", "2024-01-01")
                .param("hasta", "2024-12-31")
                .param("page", "0")
                .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray());
    }

    @Test
    void testObtenerConsolidado() throws Exception {
        List<ConsolidadoCapacitacionDTO> consolidado = Arrays.asList(
                new ConsolidadoCapacitacionDTO(1L, "Juan Perez", 5L, 3L, 85.5),
                new ConsolidadoCapacitacionDTO(2L, "Maria Lopez", 3L, 2L, 90.0)
        );

        when(service.obtenerConsolidado()).thenReturn(consolidado);

        mockMvc.perform(get("/api/capacitacion/consolidado"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].idEmpleado").value(1L))
                .andExpect(jsonPath("$[0].nombreEmpleado").value("Juan Perez"))
                .andExpect(jsonPath("$[0].totalCursos").value(5L));
    }

    @Test
    void testFiltrar() throws Exception {
        List<CapacitacionDTO> capacitaciones = List.of(
                new CapacitacionDTO(1L, 1L, "12345678", 1L, "Curso Java", LocalDate.now(), 95.5, true)
        );
        Page<CapacitacionDTO> page = new PageImpl<>(capacitaciones);

        when(service.filtrar(any(), any(), any(), any(), any())).thenReturn(page);

        mockMvc.perform(get("/api/capacitacion/filtros")
                .param("idCurso", "1")
                .param("desde", "2024-01-01")
                .param("hasta", "2024-12-31")
                .param("certificado", "true")
                .param("page", "0")
                .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content[0].certificado").value(true));
    }
}
