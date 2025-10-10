package org.example.apprrhh.empleado.adapters.in;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.apprrhh.empleado.application.EmpleadoService;
import org.example.apprrhh.empleado.application.EmpleadoAuditoriaService;
import org.example.apprrhh.empleado.application.dto.EmpleadoDTO;
import org.example.apprrhh.empleado.application.dto.EmpleadoRequest;
import org.example.apprrhh.empleado.domain.EstadoEmpleado;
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

@WebMvcTest(EmpleadoController.class)
@WithMockUser(authorities = {"ROLE_USER"})
class EmpleadoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private EmpleadoService service;

    @MockBean
    private EmpleadoAuditoriaService auditoriaService;
    @MockBean
    private org.example.apprrhh.LogSistema.application.LogSistemaService logSistemaService;

    @MockBean
    private org.example.apprrhh.notificacion.infrastructure.AlertingService alertingService;
    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void testCrear() throws Exception {
        EmpleadoRequest request = new EmpleadoRequest(1L, 1L, 1L, "12345678", "CI", LocalDate.of(1990, 5, 15), "M", "123456789", LocalDate.now());
        EmpleadoDTO response = new EmpleadoDTO(1L, 1L, 1L, 1L, "12345678", "CI", LocalDate.of(1990, 5, 15), "M", "123456789", LocalDate.now(), EstadoEmpleado.VIGENTE);

        when(service.crear(any(EmpleadoRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/empleados")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.idEmpleado").value(1L))
                .andExpect(jsonPath("$.nroDoc").value("12345678"))
                .andExpect(jsonPath("$.estado").value("VIGENTE"));
    }

    @Test
    void testObtener() throws Exception {
        EmpleadoDTO response = new EmpleadoDTO(1L, 1L, 1L, 1L, "12345678", "CI", LocalDate.of(1990, 5, 15), "M", "123456789", LocalDate.now(), EstadoEmpleado.VIGENTE);

        when(service.obtener(1L)).thenReturn(response);

        mockMvc.perform(get("/api/empleados/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idEmpleado").value(1L))
                .andExpect(jsonPath("$.nroDoc").value("12345678"))
                .andExpect(jsonPath("$.idDepartamento").value(1L));
    }

    @Test
    void testListar() throws Exception {
        List<EmpleadoDTO> empleados = Arrays.asList(
                new EmpleadoDTO(1L, 1L, 1L, 1L, "12345678", "CI", LocalDate.of(1990, 5, 15), "M", "123456789", LocalDate.now(), EstadoEmpleado.VIGENTE),
                new EmpleadoDTO(2L, 1L, 2L, 2L, "87654321", "CI", LocalDate.of(1988, 8, 20), "F", "987654321", LocalDate.now(), EstadoEmpleado.VIGENTE)
        );
        Page<EmpleadoDTO> page = new PageImpl<>(empleados);

        when(service.listar(any(PageRequest.class))).thenReturn(page);

        mockMvc.perform(get("/api/empleados")
                .param("page", "0")
                .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content[0].nroDoc").value("12345678"))
                .andExpect(jsonPath("$.content[1].nroDoc").value("87654321"));
    }

    @Test
    void testActivar() throws Exception {
        EmpleadoDTO response = new EmpleadoDTO(1L, 1L, 1L, 1L, "12345678", "CI", LocalDate.of(1990, 5, 15), "M", "123456789", LocalDate.now(), EstadoEmpleado.VIGENTE);

        when(service.activar(1L)).thenReturn(response);

        mockMvc.perform(patch("/api/empleados/1/activar")
                .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("VIGENTE"));
    }

    @Test
    void testSuspender() throws Exception {
        EmpleadoDTO response = new EmpleadoDTO(1L, 1L, 1L, 1L, "12345678", "CI", LocalDate.of(1990, 5, 15), "M", "123456789", LocalDate.now(), EstadoEmpleado.SUSPENDIDO);

        when(service.suspender(1L)).thenReturn(response);

        mockMvc.perform(patch("/api/empleados/1/suspender")
                .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("SUSPENDIDO"));
    }

    @Test
    void testRetirar() throws Exception {
        EmpleadoDTO response = new EmpleadoDTO(1L, 1L, 1L, 1L, "12345678", "CI", LocalDate.of(1990, 5, 15), "M", "123456789", LocalDate.now(), EstadoEmpleado.RETIRADO);

        when(service.retirar(1L)).thenReturn(response);

        mockMvc.perform(patch("/api/empleados/1/retirar")
                .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("RETIRADO"));
    }

    @Test
    void testEliminarLogico() throws Exception {
        mockMvc.perform(patch("/api/empleados/1/eliminar")
                .with(csrf()))
                .andExpect(status().isOk());
    }

    @Test
    void testCambiarEstado() throws Exception {
        mockMvc.perform(patch("/api/empleados/1/estado")
                .param("estado", "SUSPENDIDO")
                .with(csrf()))
                .andExpect(status().isOk());
    }

    @Test
    void testBuscarPorDepartamento() throws Exception {
        List<EmpleadoDTO> empleados = List.of(
                new EmpleadoDTO(1L, 1L, 1L, 1L, "12345678", "CI", LocalDate.of(1990, 5, 15), "M", "123456789", LocalDate.now(), EstadoEmpleado.VIGENTE)
        );
        Page<EmpleadoDTO> page = new PageImpl<>(empleados);

        when(service.buscarPorDepartamento(eq("RRHH"), any(PageRequest.class))).thenReturn(page);

        mockMvc.perform(get("/api/empleados/buscar/departamento")
                .param("nombre", "RRHH")
                .param("page", "0")
                .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].idDepartamento").value(1L));
    }

    @Test
    void testBuscarPorSucursal() throws Exception {
        List<EmpleadoDTO> empleados = List.of(
                new EmpleadoDTO(1L, 1L, 1L, 1L, "12345678", "CI", LocalDate.of(1990, 5, 15), "M", "123456789", LocalDate.now(), EstadoEmpleado.VIGENTE)
        );
        Page<EmpleadoDTO> page = new PageImpl<>(empleados);

        when(service.buscarPorSucursal(eq("Principal"), any(PageRequest.class))).thenReturn(page);

        mockMvc.perform(get("/api/empleados/buscar/sucursal")
                .param("nombre", "Principal")
                .param("page", "0")
                .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].idSucursal").value(1L));
    }
}
