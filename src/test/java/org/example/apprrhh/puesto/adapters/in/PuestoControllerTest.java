package org.example.apprrhh.puesto.adapters.in;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.apprrhh.puesto.application.PuestoService;
import org.example.apprrhh.puesto.application.dto.PuestoDTO;
import org.example.apprrhh.puesto.application.dto.PuestoRequest;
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
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(PuestoController.class)
@WithMockUser(roles = "USER")
class PuestoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private PuestoService puestoService;
    @MockBean
    private org.example.apprrhh.LogSistema.application.LogSistemaService logSistemaService;
    @MockBean
    private org.example.apprrhh.notificacion.infrastructure.AlertingService alertingService;
    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void getAll_ShouldReturnPageOfPuestos() throws Exception {
        // Given
        List<PuestoDTO> puestos = List.of(
                new PuestoDTO(1L, "Desarrollador Senior", "Senior", 5000.0, "Desarrollo de software", true),
                new PuestoDTO(2L, "Analista Junior", "Junior", 2500.0, "Análisis de sistemas", true)
        );
        Page<PuestoDTO> page = new PageImpl<>(puestos, PageRequest.of(0, 10), puestos.size());

        when(puestoService.findAll(any(Pageable.class))).thenReturn(page);

        // When & Then
        mockMvc.perform(get("/api/puestos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content[0].titulo").value("Desarrollador Senior"))
                .andExpect(jsonPath("$.content[1].nivel").value("Junior"));
    }

    @Test
    void getById_ShouldReturnPuesto() throws Exception {
        // Given
        Long id = 1L;
        PuestoDTO response = new PuestoDTO(
                1L,
                "Arquitecto de Software",
                "Senior",
                7000.0,
                "Diseño de arquitecturas de software",
                true
        );

        when(puestoService.findById(id)).thenReturn(Optional.of(response));

        // When & Then
        mockMvc.perform(get("/api/puestos/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idPuesto").value(1L))
                .andExpect(jsonPath("$.titulo").value("Arquitecto de Software"))
                .andExpect(jsonPath("$.salarioBase").value(7000.0));
    }

    @Test
    void getById_WhenNotFound_ShouldReturnNotFound() throws Exception {
        // Given
        Long id = 999L;
        when(puestoService.findById(id)).thenReturn(Optional.empty());

        // When & Then
        mockMvc.perform(get("/api/puestos/{id}", id))
                .andExpect(status().isNotFound());
    }

    @Test
    void create_ShouldReturnCreatedPuesto() throws Exception {
        // Given
        PuestoRequest request = new PuestoRequest(
                "Gerente de Proyecto",
                "Senior",
                6000.0,
                "Gestión y coordinación de proyectos de desarrollo"
        );

        PuestoDTO response = new PuestoDTO(
                1L,
                "Gerente de Proyecto",
                "Senior",
                6000.0,
                "Gestión y coordinación de proyectos de desarrollo",
                true
        );

        when(puestoService.create(any(PuestoRequest.class))).thenReturn(response);

        // When & Then
        mockMvc.perform(post("/api/puestos")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.idPuesto").value(1L))
                .andExpect(jsonPath("$.titulo").value("Gerente de Proyecto"))
                .andExpect(jsonPath("$.nivel").value("Senior"))
                .andExpect(jsonPath("$.salarioBase").value(6000.0));
    }

    @Test
    void update_ShouldReturnUpdatedPuesto() throws Exception {
        // Given
        Long id = 1L;
        PuestoRequest request = new PuestoRequest(
                "Desarrollador Full Stack",
                "Mid",
                4000.0,
                "Desarrollo front-end y back-end"
        );

        PuestoDTO response = new PuestoDTO(
                1L,
                "Desarrollador Full Stack",
                "Mid",
                4000.0,
                "Desarrollo front-end y back-end",
                true
        );

        when(puestoService.update(eq(id), any(PuestoRequest.class))).thenReturn(Optional.of(response));

        // When & Then
        mockMvc.perform(put("/api/puestos/{id}", id)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.titulo").value("Desarrollador Full Stack"))
                .andExpect(jsonPath("$.nivel").value("Mid"))
                .andExpect(jsonPath("$.salarioBase").value(4000.0));
    }

    @Test
    void update_WhenNotFound_ShouldReturnNotFound() throws Exception {
        // Given
        Long id = 999L;
        PuestoRequest request = new PuestoRequest(
                "Puesto No Existe",
                "Junior",
                2000.0,
                "Descripción"
        );

        when(puestoService.update(eq(id), any(PuestoRequest.class))).thenReturn(Optional.empty());

        // When & Then
        mockMvc.perform(put("/api/puestos/{id}", id)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void activar_ShouldReturnOk() throws Exception {
        // Given
        Long id = 1L;

        // When & Then
        mockMvc.perform(patch("/api/puestos/{id}/activar", id)
                        .with(csrf()))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void eliminar_ShouldReturnOk() throws Exception {
        // Given
        Long id = 1L;

        // When & Then
        mockMvc.perform(patch("/api/puestos/{id}/eliminar", id)
                        .with(csrf()))
                .andExpect(status().isOk());
    }
}
