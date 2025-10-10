package org.example.apprrhh.dependiente.adapters.in;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.apprrhh.dependiente.application.DependienteService;
import org.example.apprrhh.dependiente.application.dto.DependienteDTO;
import org.example.apprrhh.dependiente.application.dto.DependienteRequest;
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

@WebMvcTest(DependienteController.class)
@WithMockUser(authorities = {"ROLE_USER"})
class DependienteControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private DependienteService service;
    @MockBean
    private org.example.apprrhh.LogSistema.application.LogSistemaService logSistemaService;

    @MockBean
    private org.example.apprrhh.notificacion.infrastructure.AlertingService alertingService;
    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void testCrear() throws Exception {
        DependienteRequest request = new DependienteRequest(1L, 1L, "Ana García", LocalDate.of(2010, 5, 15), "12345678", true);
        DependienteDTO response = new DependienteDTO(1L, 1L, 1L, "Ana García", LocalDate.of(2010, 5, 15), "12345678", true);

        when(service.crear(any(DependienteRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/dependientes")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idDependiente").value(1L))
                .andExpect(jsonPath("$.nombre").value("Ana García"))
                .andExpect(jsonPath("$.idEmpleado").value(1L));
    }

    @Test
    void testObtener() throws Exception {
        DependienteDTO response = new DependienteDTO(1L, 1L, 1L, "Ana García", LocalDate.of(2010, 5, 15), "12345678", true);

        when(service.obtener(1L)).thenReturn(response);

        mockMvc.perform(get("/api/dependientes/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idDependiente").value(1L))
                .andExpect(jsonPath("$.nombre").value("Ana García"));
    }

    @Test
    void testListar() throws Exception {
        List<DependienteDTO> dependientes = Arrays.asList(
                new DependienteDTO(1L, 1L, 1L, "Ana García", LocalDate.of(2010, 5, 15), "12345678", true),
                new DependienteDTO(2L, 1L, 1L, "Carlos García", LocalDate.of(2012, 8, 20), "87654321", false)
        );
        Page<DependienteDTO> page = new PageImpl<>(dependientes);

        when(service.listar(any(PageRequest.class))).thenReturn(page);

        mockMvc.perform(get("/api/dependientes")
                .param("page", "0")
                .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content[0].nombre").value("Ana García"))
                .andExpect(jsonPath("$.content[1].nombre").value("Carlos García"));
    }

    @Test
    void testActualizar() throws Exception {
        DependienteRequest request = new DependienteRequest(1L, 1L, "Ana García López", LocalDate.of(2010, 5, 15), "12345678", true);
        DependienteDTO response = new DependienteDTO(1L, 1L, 1L, "Ana García López", LocalDate.of(2010, 5, 15), "12345678", true);

        when(service.actualizar(eq(1L), any(DependienteRequest.class))).thenReturn(response);

        mockMvc.perform(put("/api/dependientes/1")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre").value("Ana García López"));
    }

    @Test
    void testEliminar() throws Exception {
        mockMvc.perform(delete("/api/dependientes/1")
                .with(csrf()))
                .andExpect(status().isNoContent());
    }

    @Test
    void testListarPorEmpleado() throws Exception {
        List<DependienteDTO> dependientes = List.of(
                new DependienteDTO(1L, 1L, 1L, "Ana García", LocalDate.of(2010, 5, 15), "12345678", true)
        );
        Page<DependienteDTO> page = new PageImpl<>(dependientes);

        when(service.listarPorEmpleado(eq(1L), any(PageRequest.class))).thenReturn(page);

        mockMvc.perform(get("/api/dependientes/empleado/1")
                .param("page", "0")
                .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].idEmpleado").value(1L));
    }
}
