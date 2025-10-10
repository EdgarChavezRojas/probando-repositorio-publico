package org.example.apprrhh.departamento.adapters.in;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.apprrhh.departamento.application.DepartamentoService;
import org.example.apprrhh.departamento.application.dto.DepartamentoDTO;
import org.example.apprrhh.departamento.application.dto.DepartamentoRequest;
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

import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(DepartamentoController.class)
@WithMockUser(authorities = {"ROLE_USER"})
class DepartamentoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private DepartamentoService service;
    @MockBean
    private org.example.apprrhh.LogSistema.application.LogSistemaService logSistemaService;

    @MockBean
    private org.example.apprrhh.notificacion.infrastructure.AlertingService alertingService;
    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void testCreate() throws Exception {
        DepartamentoRequest request = new DepartamentoRequest("Recursos Humanos", "Gestión del personal", 1L);
        DepartamentoDTO response = new DepartamentoDTO(1L, "Recursos Humanos", "Gestión del personal", 1L, true);

        when(service.create(any(DepartamentoRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/departamentos")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.idDepartamento").value(1L))
                .andExpect(jsonPath("$.nombre").value("Recursos Humanos"));
    }

    @Test
    void testGetById() throws Exception {
        DepartamentoDTO response = new DepartamentoDTO(1L, "Recursos Humanos", "Gestión del personal", 1L,true);

        when(service.findById(1L)).thenReturn(response);

        mockMvc.perform(get("/api/departamentos/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idDepartamento").value(1L))
                .andExpect(jsonPath("$.nombre").value("Recursos Humanos"));
    }

    @Test
    void testGetAll() throws Exception {
        List<DepartamentoDTO> departamentos = Arrays.asList(
                new DepartamentoDTO(1L, "Recursos Humanos", "Gestión del personal",1L ,true),
                new DepartamentoDTO(2L, "Finanzas", "Gestión financiera", 2L,true)
        );
        Page<DepartamentoDTO> page = new PageImpl<>(departamentos);

        when(service.findAll(any(PageRequest.class))).thenReturn(page);

        mockMvc.perform(get("/api/departamentos")
                .param("page", "0")
                .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content[0].nombre").value("Recursos Humanos"))
                .andExpect(jsonPath("$.content[1].nombre").value("Finanzas"));
    }

    @Test
    void testUpdate() throws Exception {
        DepartamentoRequest request = new DepartamentoRequest("RRHH Actualizado", "Descripción actualizada", 1L);
        DepartamentoDTO response = new DepartamentoDTO(1L, "RRHH Actualizado", "Descripción actualizada", 1L,true);

        when(service.update(eq(1L), any(DepartamentoRequest.class))).thenReturn(response);

        mockMvc.perform(put("/api/departamentos/1")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre").value("RRHH Actualizado"));
    }

    @Test
    @WithMockUser(authorities = {"ROLE_ADMIN"})
    void testActivar() throws Exception {
        mockMvc.perform(patch("/api/departamentos/1/activar")
                .with(csrf()))
                .andExpect(status().isOk());
    }
}
