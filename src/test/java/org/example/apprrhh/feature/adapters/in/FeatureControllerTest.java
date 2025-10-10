package org.example.apprrhh.feature.adapters.in;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.apprrhh.feature.application.FeatureService;
import org.example.apprrhh.feature.application.dto.FeatureDTO;
import org.example.apprrhh.feature.application.dto.FeatureRequest;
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

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(FeatureController.class)
class FeatureControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private FeatureService service;
    @MockBean
    private org.example.apprrhh.LogSistema.application.LogSistemaService logSistemaService;

    @MockBean
    private org.example.apprrhh.notificacion.infrastructure.AlertingService alertingService;
    @Autowired
    private ObjectMapper objectMapper;

    private FeatureRequest featureRequest;
    private FeatureDTO featureDTO;

    @BeforeEach
    void setUp() {
        featureRequest = new FeatureRequest(
                "Habilidad Técnica",
                "Capacidad técnica para desarrollo de software"
        );

        featureDTO = new FeatureDTO(
                1L,
                "Habilidad Técnica",
                "Capacidad técnica para desarrollo de software"
        );
    }

    @Test
    @WithMockUser(roles = "USER")
    void testCreate() throws Exception {
        when(service.create(any(FeatureRequest.class))).thenReturn(featureDTO);

        mockMvc.perform(post("/api/features")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(featureRequest)))
                .andExpect(status().isCreated())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.nombre").value("Habilidad Técnica"))
                .andExpect(jsonPath("$.descripcion").value("Capacidad técnica para desarrollo de software"));

        verify(service).create(any(FeatureRequest.class));
    }

    @Test
    @WithMockUser(roles = "USER")
    void testGetById() throws Exception {
        when(service.findById(1L)).thenReturn(featureDTO);

        mockMvc.perform(get("/api/features/1")
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.nombre").value("Habilidad Técnica"))
                .andExpect(jsonPath("$.descripcion").value("Capacidad técnica para desarrollo de software"));

        verify(service).findById(1L);
    }

    @Test
    @WithMockUser(roles = "USER")
    void testGetAll() throws Exception {
        Pageable pageable = PageRequest.of(0, 10);
        Page<FeatureDTO> page = new PageImpl<>(List.of(featureDTO), pageable, 1);

        when(service.findAll(any(Pageable.class))).thenReturn(page);

        mockMvc.perform(get("/api/features")
                        .with(csrf())
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content[0].id").value(1L))
                .andExpect(jsonPath("$.content[0].nombre").value("Habilidad Técnica"))
                .andExpect(jsonPath("$.totalElements").value(1));

        verify(service).findAll(any(Pageable.class));
    }

    @Test
    @WithMockUser(roles = "USER")
    void testUpdate() throws Exception {
        when(service.update(eq(1L), any(FeatureRequest.class))).thenReturn(featureDTO);

        mockMvc.perform(put("/api/features/1")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(featureRequest)))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.nombre").value("Habilidad Técnica"));

        verify(service).update(eq(1L), any(FeatureRequest.class));
    }

    @Test
    @WithMockUser(roles = "USER")
    void testDelete() throws Exception {
        doNothing().when(service).delete(1L);

        mockMvc.perform(delete("/api/features/1")
                        .with(csrf()))
                .andExpect(status().isNoContent());

        verify(service).delete(1L);
    }
}
