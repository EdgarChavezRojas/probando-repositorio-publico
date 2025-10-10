package org.example.apprrhh.parametroAntiguedad.adapters.in;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.apprrhh.parametroAntiguedad.application.ParametroAntiguedadService;
import org.example.apprrhh.parametroAntiguedad.application.dto.ParametroAntiguedadDTO;
import org.example.apprrhh.parametroAntiguedad.application.dto.ParametroAntiguedadRequest;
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
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ParametroAntiguedadController.class)
@WithMockUser(roles = "USER")
class ParametroAntiguedadControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ParametroAntiguedadService parametroAntiguedadService;
    @MockBean
    private org.example.apprrhh.LogSistema.application.LogSistemaService logSistemaService;
    @MockBean
    private org.example.apprrhh.notificacion.infrastructure.AlertingService alertingService;
    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void create_ShouldReturnCreatedParametroAntiguedad() throws Exception {
        // Given
        ParametroAntiguedadRequest request = new ParametroAntiguedadRequest(
                LocalDate.of(2025, 1, 1),
                LocalDate.of(2025, 12, 31),
                0,
                2,
                5.0
        );

        ParametroAntiguedadDTO response = new ParametroAntiguedadDTO(
                1L,
                LocalDate.of(2025, 1, 1),
                LocalDate.of(2025, 12, 31),
                0,
                2,
                5.0
        );

        when(parametroAntiguedadService.create(any(ParametroAntiguedadRequest.class))).thenReturn(response);

        // When & Then
        mockMvc.perform(post("/api/parametro-antiguedad")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.idParam").value(1L))
                .andExpect(jsonPath("$.vigenciaDesde").value("2025-01-01"))
                .andExpect(jsonPath("$.vigenciaHasta").value("2025-12-31"))
                .andExpect(jsonPath("$.aniosDesde").value(0))
                .andExpect(jsonPath("$.aniosHasta").value(2))
                .andExpect(jsonPath("$.porcentaje").value(5.0));
    }

    @Test
    void update_ShouldReturnUpdatedParametroAntiguedad() throws Exception {
        // Given
        Long id = 1L;
        ParametroAntiguedadRequest request = new ParametroAntiguedadRequest(
                LocalDate.of(2025, 1, 1),
                LocalDate.of(2025, 12, 31),
                3,
                5,
                10.0
        );

        ParametroAntiguedadDTO response = new ParametroAntiguedadDTO(
                1L,
                LocalDate.of(2025, 1, 1),
                LocalDate.of(2025, 12, 31),
                3,
                5,
                10.0
        );

        when(parametroAntiguedadService.update(eq(id), any(ParametroAntiguedadRequest.class))).thenReturn(response);

        // When & Then
        mockMvc.perform(put("/api/parametro-antiguedad/{id}", id)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.aniosDesde").value(3))
                .andExpect(jsonPath("$.aniosHasta").value(5))
                .andExpect(jsonPath("$.porcentaje").value(10.0));
    }

    @Test
    void listAll_ShouldReturnPageOfParametrosAntiguedad() throws Exception {
        // Given
        List<ParametroAntiguedadDTO> parametros = List.of(
                new ParametroAntiguedadDTO(1L, LocalDate.of(2025, 1, 1), LocalDate.of(2025, 12, 31), 0, 2, 5.0),
                new ParametroAntiguedadDTO(2L, LocalDate.of(2025, 1, 1), LocalDate.of(2025, 12, 31), 3, 5, 10.0)
        );
        Page<ParametroAntiguedadDTO> page = new PageImpl<>(parametros, PageRequest.of(0, 10), parametros.size());

        when(parametroAntiguedadService.listAll(any(Pageable.class))).thenReturn(page);

        // When & Then
        mockMvc.perform(get("/api/parametro-antiguedad"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content[0].porcentaje").value(5.0))
                .andExpect(jsonPath("$.content[1].porcentaje").value(10.0));
    }

    @Test
    void delete_ShouldReturnNoContent() throws Exception {
        // Given
        Long id = 1L;

        // When & Then
        mockMvc.perform(delete("/api/parametro-antiguedad/{id}", id)
                        .with(csrf()))
                .andExpect(status().isNoContent());
    }

    @Test
    void findByRangoVigencia_ShouldReturnParametrosByVigencia() throws Exception {
        // Given
        LocalDate inicio = LocalDate.of(2025, 1, 1);
        LocalDate fin = LocalDate.of(2025, 12, 31);

        List<ParametroAntiguedadDTO> parametros = List.of(
                new ParametroAntiguedadDTO(1L, LocalDate.of(2025, 1, 1), LocalDate.of(2025, 12, 31), 0, 2, 5.0),
                new ParametroAntiguedadDTO(2L, LocalDate.of(2025, 6, 1), LocalDate.of(2025, 12, 31), 3, 5, 10.0)
        );
        Page<ParametroAntiguedadDTO> page = new PageImpl<>(parametros, PageRequest.of(0, 10), parametros.size());

        when(parametroAntiguedadService.findByRangoVigencia(eq(inicio), eq(fin), any(Pageable.class))).thenReturn(page);

        // When & Then
        mockMvc.perform(get("/api/parametro-antiguedad/vigencia")
                        .param("inicio", "2025-01-01")
                        .param("fin", "2025-12-31"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content[0].vigenciaDesde").value("2025-01-01"))
                .andExpect(jsonPath("$.content[1].vigenciaDesde").value("2025-06-01"));
    }
}
