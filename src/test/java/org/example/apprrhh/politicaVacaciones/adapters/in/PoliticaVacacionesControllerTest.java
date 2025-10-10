package org.example.apprrhh.politicaVacaciones.adapters.in;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.apprrhh.politicaVacaciones.application.PoliticaVacacionesService;
import org.example.apprrhh.politicaVacaciones.application.dto.PoliticaVacacionesDTO;
import org.example.apprrhh.politicaVacaciones.application.dto.PoliticaVacacionesRequest;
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

@WebMvcTest(PoliticaVacacionesController.class)
@WithMockUser(roles = "USER")
class PoliticaVacacionesControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private PoliticaVacacionesService politicaVacacionesService;
    @MockBean
    private org.example.apprrhh.LogSistema.application.LogSistemaService logSistemaService;
    @MockBean
    private org.example.apprrhh.notificacion.infrastructure.AlertingService alertingService;
    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void getAll_ShouldReturnPageOfPoliticasVacaciones() throws Exception {
        // Given
        List<PoliticaVacacionesDTO> politicas = List.of(
                new PoliticaVacacionesDTO(1L, "Política Estándar", 15, "{\"acumulacion\":\"anual\"}"),
                new PoliticaVacacionesDTO(2L, "Política Ejecutivos", 20, "{\"acumulacion\":\"anual\",\"transferible\":true}")
        );
        Page<PoliticaVacacionesDTO> page = new PageImpl<>(politicas, PageRequest.of(0, 10), politicas.size());

        when(politicaVacacionesService.findAll(any(Pageable.class))).thenReturn(page);

        // When & Then
        mockMvc.perform(get("/api/politica-vacaciones"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content[0].nombre").value("Política Estándar"))
                .andExpect(jsonPath("$.content[1].diasAnuales").value(20));
    }

    @Test
    void getById_ShouldReturnPoliticaVacaciones() throws Exception {
        // Given
        Long id = 1L;
        PoliticaVacacionesDTO response = new PoliticaVacacionesDTO(
                1L,
                "Política Test",
                15,
                "{\"reglas\":{\"acumulacion\":\"anual\",\"maximo_dias\":30}}"
        );

        when(politicaVacacionesService.findById(id)).thenReturn(Optional.of(response));

        // When & Then
        mockMvc.perform(get("/api/politica-vacaciones/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idPoliticaVacacion").value(1L))
                .andExpect(jsonPath("$.nombre").value("Política Test"))
                .andExpect(jsonPath("$.diasAnuales").value(15));
    }

    @Test
    void getById_WhenNotFound_ShouldReturnNotFound() throws Exception {
        // Given
        Long id = 999L;
        when(politicaVacacionesService.findById(id)).thenReturn(Optional.empty());

        // When & Then
        mockMvc.perform(get("/api/politica-vacaciones/{id}", id))
                .andExpect(status().isNotFound());
    }

    @Test
    void create_ShouldReturnCreatedPoliticaVacaciones() throws Exception {
        // Given
        PoliticaVacacionesRequest request = new PoliticaVacacionesRequest(
                "Nueva Política",
                18,
                "{\"acumulacion\":\"anual\",\"transferible\":false,\"vencimiento\":\"31-dic\"}"
        );

        PoliticaVacacionesDTO response = new PoliticaVacacionesDTO(
                1L,
                "Nueva Política",
                18,
                "{\"acumulacion\":\"anual\",\"transferible\":false,\"vencimiento\":\"31-dic\"}"
        );

        when(politicaVacacionesService.create(any(PoliticaVacacionesRequest.class))).thenReturn(response);

        // When & Then
        mockMvc.perform(post("/api/politica-vacaciones")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.idPoliticaVacacion").value(1L))
                .andExpect(jsonPath("$.nombre").value("Nueva Política"))
                .andExpect(jsonPath("$.diasAnuales").value(18));
    }

    @Test
    void update_ShouldReturnUpdatedPoliticaVacaciones() throws Exception {
        // Given
        Long id = 1L;
        PoliticaVacacionesRequest request = new PoliticaVacacionesRequest(
                "Política Actualizada",
                22,
                "{\"acumulacion\":\"anual\",\"transferible\":true}"
        );

        PoliticaVacacionesDTO response = new PoliticaVacacionesDTO(
                1L,
                "Política Actualizada",
                22,
                "{\"acumulacion\":\"anual\",\"transferible\":true}"
        );

        when(politicaVacacionesService.update(eq(id), any(PoliticaVacacionesRequest.class)))
                .thenReturn(Optional.of(response));

        // When & Then
        mockMvc.perform(put("/api/politica-vacaciones/{id}", id)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre").value("Política Actualizada"))
                .andExpect(jsonPath("$.diasAnuales").value(22));
    }

    @Test
    void update_WhenNotFound_ShouldReturnNotFound() throws Exception {
        // Given
        Long id = 999L;
        PoliticaVacacionesRequest request = new PoliticaVacacionesRequest(
                "Política No Existe",
                20,
                "{}"
        );

        when(politicaVacacionesService.update(eq(id), any(PoliticaVacacionesRequest.class)))
                .thenReturn(Optional.empty());

        // When & Then
        mockMvc.perform(put("/api/politica-vacaciones/{id}", id)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound());
    }

    @Test
    void delete_ShouldReturnNoContent() throws Exception {
        // Given
        Long id = 1L;

        // When & Then
        mockMvc.perform(delete("/api/politica-vacaciones/{id}", id)
                        .with(csrf()))
                .andExpect(status().isNoContent());
    }
}
