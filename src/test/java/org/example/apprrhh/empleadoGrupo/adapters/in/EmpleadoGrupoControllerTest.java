package org.example.apprrhh.empleadoGrupo.adapters.in;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.apprrhh.empleadoGrupo.application.EmpleadoGrupoService;
import org.example.apprrhh.empleadoGrupo.application.dto.EmpleadoGrupoDTO;
import org.example.apprrhh.empleadoGrupo.application.dto.EmpleadoGrupoRequest;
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

@WebMvcTest(EmpleadoGrupoController.class)
class EmpleadoGrupoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private EmpleadoGrupoService service;
    @MockBean
    private org.example.apprrhh.LogSistema.application.LogSistemaService logSistemaService;

    @MockBean
    private org.example.apprrhh.notificacion.infrastructure.AlertingService alertingService;
    @Autowired
    private ObjectMapper objectMapper;

    private EmpleadoGrupoRequest empleadoGrupoRequest;
    private EmpleadoGrupoDTO empleadoGrupoDTO;

    @BeforeEach
    void setUp() {
        empleadoGrupoRequest = new EmpleadoGrupoRequest(
                1L,
                1L,
                LocalDate.of(2024, 1, 1),
                LocalDate.of(2024, 12, 31)
        );

        empleadoGrupoDTO = new EmpleadoGrupoDTO(
                1L,
                1L,
                LocalDate.of(2024, 1, 1),
                LocalDate.of(2024, 12, 31)
        );
    }

    @Test
    @WithMockUser(roles = "USER")
    void testAsignar() throws Exception {
        when(service.asignar(any(EmpleadoGrupoRequest.class))).thenReturn(empleadoGrupoDTO);

        mockMvc.perform(post("/api/empleado-grupo")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(empleadoGrupoRequest)))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.idEmpleado").value(1L))
                .andExpect(jsonPath("$.idGrupo").value(1L))
                .andExpect(jsonPath("$.vigenteDesde").value("2024-01-01"))
                .andExpect(jsonPath("$.vigenteHasta").value("2024-12-31"));

        verify(service).asignar(any(EmpleadoGrupoRequest.class));
    }

    @Test
    @WithMockUser(roles = "USER")
    void testListarPorEmpleado() throws Exception {
        Pageable pageable = PageRequest.of(0, 10);
        Page<EmpleadoGrupoDTO> page = new PageImpl<>(List.of(empleadoGrupoDTO), pageable, 1);

        when(service.listarPorEmpleado(eq(1L), any(Pageable.class))).thenReturn(page);

        mockMvc.perform(get("/api/empleado-grupo/empleado/1")
                        .with(csrf())
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content[0].idEmpleado").value(1L))
                .andExpect(jsonPath("$.content[0].idGrupo").value(1L))
                .andExpect(jsonPath("$.totalElements").value(1));

        verify(service).listarPorEmpleado(eq(1L), any(Pageable.class));
    }

    @Test
    @WithMockUser(roles = "USER")
    void testListarPorGrupo() throws Exception {
        Pageable pageable = PageRequest.of(0, 10);
        Page<EmpleadoGrupoDTO> page = new PageImpl<>(List.of(empleadoGrupoDTO), pageable, 1);

        when(service.listarPorGrupo(eq(1L), any(Pageable.class))).thenReturn(page);

        mockMvc.perform(get("/api/empleado-grupo/grupo/1")
                        .with(csrf())
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content[0].idEmpleado").value(1L))
                .andExpect(jsonPath("$.content[0].idGrupo").value(1L))
                .andExpect(jsonPath("$.totalElements").value(1));

        verify(service).listarPorGrupo(eq(1L), any(Pageable.class));
    }

    @Test
    @WithMockUser(roles = "USER")
    void testEliminar() throws Exception {
        doNothing().when(service).eliminar(1L, 1L);

        mockMvc.perform(delete("/api/empleado-grupo/1/1")
                        .with(csrf()))
                .andExpect(status().isOk());

        verify(service).eliminar(1L, 1L);
    }

    @Test
    @WithMockUser(roles = "USER")
    void testListarTodo() throws Exception {
        Pageable pageable = PageRequest.of(0, 10);
        Page<EmpleadoGrupoDTO> page = new PageImpl<>(List.of(empleadoGrupoDTO), pageable, 1);

        when(service.listarTodo(any(Pageable.class))).thenReturn(page);

        mockMvc.perform(get("/api/empleado-grupo")
                        .with(csrf())
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content[0].idEmpleado").value(1L))
                .andExpect(jsonPath("$.content[0].idGrupo").value(1L))
                .andExpect(jsonPath("$.totalElements").value(1));

        verify(service).listarTodo(any(Pageable.class));
    }

    @Test
    @WithMockUser(roles = "USER")
    void testUpdate() throws Exception {
        when(service.update(eq(1L), eq(1L), any(EmpleadoGrupoRequest.class))).thenReturn(empleadoGrupoDTO);

        mockMvc.perform(put("/api/empleado-grupo/1/1")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(empleadoGrupoRequest)))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.idEmpleado").value(1L))
                .andExpect(jsonPath("$.idGrupo").value(1L))
                .andExpect(jsonPath("$.vigenteDesde").value("2024-01-01"))
                .andExpect(jsonPath("$.vigenteHasta").value("2024-12-31"));

        verify(service).update(eq(1L), eq(1L), any(EmpleadoGrupoRequest.class));
    }
}
