package org.example.apprrhh.ingresoEmpleado.adapters.in;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.apprrhh.ingresoEmpleado.application.IngresoEmpleadoService;
import org.example.apprrhh.ingresoEmpleado.application.dto.IngresoEmpleadoDTO;
import org.example.apprrhh.ingresoEmpleado.application.dto.IngresoEmpleadoRequest;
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

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(IngresoEmpleadoController.class)
class IngresoEmpleadoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private IngresoEmpleadoService service;
    @MockBean
    private org.example.apprrhh.LogSistema.application.LogSistemaService logSistemaService;

    @MockBean
    private org.example.apprrhh.notificacion.infrastructure.AlertingService alertingService;
    @Autowired
    private ObjectMapper objectMapper;

    private IngresoEmpleadoRequest ingresoRequest;
    private IngresoEmpleadoDTO ingresoDTO;

    @BeforeEach
    void setUp() {
        ingresoRequest = new IngresoEmpleadoRequest(
                1L,
                1L,
                LocalDate.of(2024, 1, 15),
                40,
                new BigDecimal("1500.00"),
                "2024-01"
        );

        ingresoDTO = new IngresoEmpleadoDTO(
                1L,
                1L,
                1L,
                LocalDate.of(2024, 1, 15),
                40,
                new BigDecimal("1500.00"),
                "2024-01",
                "PENDIENTE",
                null
        );
    }

    @Test
    @WithMockUser(roles = "USER")
    void testCrear() throws Exception {
        when(service.crear(any(IngresoEmpleadoRequest.class))).thenReturn(ingresoDTO);

        mockMvc.perform(post("/api/ingreso-empleado")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(ingresoRequest)))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.idIngreso").value(1L))
                .andExpect(jsonPath("$.idEmpleado").value(1L))
                .andExpect(jsonPath("$.monto").value(1500.00))
                .andExpect(jsonPath("$.periodo").value("2024-01"))
                .andExpect(jsonPath("$.estado").value("PENDIENTE"));

        verify(service).crear(any(IngresoEmpleadoRequest.class));
    }

    @Test
    @WithMockUser(roles = "USER")
    void testActualizar() throws Exception {
        when(service.actualizar(eq(1L), any(IngresoEmpleadoRequest.class))).thenReturn(ingresoDTO);

        mockMvc.perform(put("/api/ingreso-empleado/1")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(ingresoRequest)))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.idIngreso").value(1L))
                .andExpect(jsonPath("$.monto").value(1500.00));

        verify(service).actualizar(eq(1L), any(IngresoEmpleadoRequest.class));
    }

    @Test
    @WithMockUser(roles = "USER")
    void testAprobar() throws Exception {
        IngresoEmpleadoDTO ingresoAprobado = new IngresoEmpleadoDTO(
                1L, 1L, 1L, LocalDate.of(2024, 1, 15), 40,
                new BigDecimal("1500.00"), "2024-01", "APROBADO", 2L
        );

        when(service.aprobar(1L, 2L)).thenReturn(ingresoAprobado);

        mockMvc.perform(post("/api/ingreso-empleado/1/aprobar")
                        .with(csrf())
                        .param("usuario", "2"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.estado").value("APROBADO"))
                .andExpect(jsonPath("$.aprobadoPor").value(2L));

        verify(service).aprobar(1L, 2L);
    }

    @Test
    @WithMockUser(roles = "USER")
    void testRechazar() throws Exception {
        IngresoEmpleadoDTO ingresoRechazado = new IngresoEmpleadoDTO(
                1L, 1L, 1L, LocalDate.of(2024, 1, 15), 40,
                new BigDecimal("1500.00"), "2024-01", "RECHAZADO", 2L
        );

        when(service.rechazar(1L, 2L)).thenReturn(ingresoRechazado);

        mockMvc.perform(post("/api/ingreso-empleado/1/rechazar")
                        .with(csrf())
                        .param("usuario", "2"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.estado").value("RECHAZADO"))
                .andExpect(jsonPath("$.aprobadoPor").value(2L));

        verify(service).rechazar(1L, 2L);
    }

    @Test
    @WithMockUser(roles = "USER")
    void testEliminar() throws Exception {
        doNothing().when(service).eliminar(1L);

        mockMvc.perform(delete("/api/ingreso-empleado/1")
                        .with(csrf()))
                .andExpect(status().isNoContent());

        verify(service).eliminar(1L);
    }

    @Test
    @WithMockUser(roles = "USER")
    void testListar() throws Exception {
        Pageable pageable = PageRequest.of(0, 10);
        Page<IngresoEmpleadoDTO> page = new PageImpl<>(List.of(ingresoDTO), pageable, 1);

        when(service.listar(any(Pageable.class))).thenReturn(page);

        mockMvc.perform(get("/api/ingreso-empleado")
                        .with(csrf())
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content[0].idIngreso").value(1L))
                .andExpect(jsonPath("$.totalElements").value(1));

        verify(service).listar(any(Pageable.class));
    }

    @Test
    @WithMockUser(roles = "USER")
    void testListarPorEmpleado() throws Exception {
        Pageable pageable = PageRequest.of(0, 10);
        Page<IngresoEmpleadoDTO> page = new PageImpl<>(List.of(ingresoDTO), pageable, 1);

        when(service.listarPorEmpleado(eq(1L), any(Pageable.class))).thenReturn(page);

        mockMvc.perform(get("/api/ingreso-empleado/empleado/1")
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
        Page<IngresoEmpleadoDTO> page = new PageImpl<>(List.of(ingresoDTO), pageable, 1);

        when(service.listarPorPeriodo(eq("2024-01"), any(Pageable.class))).thenReturn(page);

        mockMvc.perform(get("/api/ingreso-empleado/periodo/2024-01")
                        .with(csrf())
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content[0].periodo").value("2024-01"))
                .andExpect(jsonPath("$.totalElements").value(1));

        verify(service).listarPorPeriodo(eq("2024-01"), any(Pageable.class));
    }
}
