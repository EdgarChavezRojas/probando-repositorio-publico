package org.example.apprrhh.empleadoBeneficio.adapters.in;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.apprrhh.empleadoBeneficio.application.EmpleadoBeneficioService;
import org.example.apprrhh.empleadoBeneficio.application.dto.EmpleadoBeneficioDTO;
import org.example.apprrhh.empleadoBeneficio.application.dto.EmpleadoBeneficioRequest;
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
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(EmpleadoBeneficioController.class)
class EmpleadoBeneficioControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private EmpleadoBeneficioService service;
    @MockBean
    private org.example.apprrhh.LogSistema.application.LogSistemaService logSistemaService;

    @MockBean
    private org.example.apprrhh.notificacion.infrastructure.AlertingService alertingService;
    @Autowired
    private ObjectMapper objectMapper;

    private EmpleadoBeneficioRequest empleadoBeneficioRequest;
    private EmpleadoBeneficioDTO empleadoBeneficioDTO;

    @BeforeEach
    void setUp() {
        empleadoBeneficioRequest = new EmpleadoBeneficioRequest(
                1L,
                1L,
                LocalDate.of(2024, 1, 1),
                LocalDate.of(2024, 12, 31)
        );

        empleadoBeneficioDTO = new EmpleadoBeneficioDTO(
                1L,
                1L,
                LocalDate.of(2024, 1, 1),
                LocalDate.of(2024, 12, 31)
        );
    }

    @Test
    @WithMockUser(roles = "USER")
    void testCrear() throws Exception {
        when(service.crear(any(EmpleadoBeneficioRequest.class))).thenReturn(empleadoBeneficioDTO);

        mockMvc.perform(post("/api/empleado-beneficio")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(empleadoBeneficioRequest)))
                .andExpect(status().isCreated())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.idEmpleado").value(1L))
                .andExpect(jsonPath("$.idBeneficio").value(1L))
                .andExpect(jsonPath("$.fechaInicio").value("2024-01-01"))
                .andExpect(jsonPath("$.fechaFin").value("2024-12-31"));

        verify(service).crear(any(EmpleadoBeneficioRequest.class));
    }

    @Test
    @WithMockUser(roles = "USER")
    void testObtenerPorId() throws Exception {
        when(service.obtenerPorId(1L, 1L)).thenReturn(Optional.of(empleadoBeneficioDTO));

        mockMvc.perform(get("/api/empleado-beneficio/1/1")
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.idEmpleado").value(1L))
                .andExpect(jsonPath("$.idBeneficio").value(1L))
                .andExpect(jsonPath("$.fechaInicio").value("2024-01-01"))
                .andExpect(jsonPath("$.fechaFin").value("2024-12-31"));

        verify(service).obtenerPorId(1L, 1L);
    }

    @Test
    @WithMockUser(roles = "USER")
    void testObtenerPorIdNoEncontrado() throws Exception {
        when(service.obtenerPorId(1L, 1L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/empleado-beneficio/1/1")
                        .with(csrf()))
                .andExpect(status().isNotFound());

        verify(service).obtenerPorId(1L, 1L);
    }

    @Test
    @WithMockUser(roles = "USER")
    void testListar() throws Exception {
        Pageable pageable = PageRequest.of(0, 10);
        Page<EmpleadoBeneficioDTO> page = new PageImpl<>(List.of(empleadoBeneficioDTO), pageable, 1);

        when(service.listarTodos(any(Pageable.class))).thenReturn(page);

        mockMvc.perform(get("/api/empleado-beneficio")
                        .with(csrf())
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content[0].idEmpleado").value(1L))
                .andExpect(jsonPath("$.content[0].idBeneficio").value(1L))
                .andExpect(jsonPath("$.totalElements").value(1));

        verify(service).listarTodos(any(Pageable.class));
    }

    @Test
    @WithMockUser(roles = "USER")
    void testEliminar() throws Exception {
        doNothing().when(service).eliminar(1L, 1L);

        mockMvc.perform(delete("/api/empleado-beneficio/1/1")
                        .with(csrf()))
                .andExpect(status().isNoContent());

        verify(service).eliminar(1L, 1L);
    }

    @Test
    @WithMockUser(roles = "USER")
    void testActualizar() throws Exception {
        when(service.update(eq(1L), eq(1L), any(EmpleadoBeneficioRequest.class))).thenReturn(empleadoBeneficioDTO);

        mockMvc.perform(put("/api/empleado-beneficio/1/1")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(empleadoBeneficioRequest)))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.idEmpleado").value(1L))
                .andExpect(jsonPath("$.idBeneficio").value(1L))
                .andExpect(jsonPath("$.fechaInicio").value("2024-01-01"))
                .andExpect(jsonPath("$.fechaFin").value("2024-12-31"));

        verify(service).update(eq(1L), eq(1L), any(EmpleadoBeneficioRequest.class));
    }
}
