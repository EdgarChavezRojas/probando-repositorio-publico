package org.example.apprrhh.pasoFlujo.adapters.in;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.apprrhh.pasoFlujo.application.PasoFlujoService;
import org.example.apprrhh.pasoFlujo.application.dto.PasoFlujoDTO;
import org.example.apprrhh.pasoFlujo.application.dto.PasoFlujoRequest;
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
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(PasoFlujoController.class)
@WithMockUser(roles = "USER")
class PasoFlujoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private PasoFlujoService pasoFlujoService;
    @MockBean
    private org.example.apprrhh.LogSistema.application.LogSistemaService logSistemaService;
    @MockBean
    private org.example.apprrhh.notificacion.infrastructure.AlertingService alertingService;
    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void crear_ShouldReturnCreatedPasoFlujo() throws Exception {
        // Given
        PasoFlujoRequest request = new PasoFlujoRequest(
                1L,
                1,
                "ADMIN"
        );

        PasoFlujoDTO response = new PasoFlujoDTO(
                1L,
                1L,
                1,
                "ADMIN"
        );

        when(pasoFlujoService.crear(any(PasoFlujoRequest.class))).thenReturn(response);

        // When & Then
        mockMvc.perform(post("/api/paso-flujo")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idPaso").value(1L))
                .andExpect(jsonPath("$.idFlujo").value(1L))
                .andExpect(jsonPath("$.orden").value(1))
                .andExpect(jsonPath("$.rolAprobador").value("ADMIN"));
    }

    @Test
    void actualizar_ShouldReturnUpdatedPasoFlujo() throws Exception {
        // Given
        Long id = 1L;
        PasoFlujoRequest request = new PasoFlujoRequest(
                1L,
                2,
                "SUPERVISOR"
        );

        PasoFlujoDTO response = new PasoFlujoDTO(
                1L,
                1L,
                2,
                "SUPERVISOR"
        );

        when(pasoFlujoService.actualizar(eq(id), any(PasoFlujoRequest.class))).thenReturn(response);

        // When & Then
        mockMvc.perform(put("/api/paso-flujo/{id}", id)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.orden").value(2))
                .andExpect(jsonPath("$.rolAprobador").value("SUPERVISOR"));
    }

    @Test
    void eliminar_ShouldReturnNoContent() throws Exception {
        // Given
        Long id = 1L;

        // When & Then
        mockMvc.perform(delete("/api/paso-flujo/{id}", id)
                        .with(csrf()))
                .andExpect(status().isNoContent());
    }

    @Test
    void obtenerPorId_ShouldReturnPasoFlujo() throws Exception {
        // Given
        Long id = 1L;
        PasoFlujoDTO response = new PasoFlujoDTO(
                1L,
                1L,
                1,
                "ADMIN"
        );

        when(pasoFlujoService.obtenerPorId(id)).thenReturn(response);

        // When & Then
        mockMvc.perform(get("/api/paso-flujo/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idPaso").value(1L))
                .andExpect(jsonPath("$.rolAprobador").value("ADMIN"));
    }

    @Test
    void listar_ShouldReturnPageOfPasosFlujo() throws Exception {
        // Given
        List<PasoFlujoDTO> pasos = List.of(
                new PasoFlujoDTO(1L, 1L, 1, "ADMIN"),
                new PasoFlujoDTO(2L, 1L, 2, "SUPERVISOR")
        );
        Page<PasoFlujoDTO> page = new PageImpl<>(pasos, PageRequest.of(0, 10), pasos.size());

        when(pasoFlujoService.listar(any(Pageable.class))).thenReturn(page);

        // When & Then
        mockMvc.perform(get("/api/paso-flujo"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content[0].orden").value(1))
                .andExpect(jsonPath("$.content[1].orden").value(2));
    }

    @Test
    void listarPorFlujo_ShouldReturnPasosByFlujo() throws Exception {
        // Given
        Long idFlujo = 1L;
        List<PasoFlujoDTO> pasos = List.of(
                new PasoFlujoDTO(1L, 1L, 1, "ADMIN"),
                new PasoFlujoDTO(2L, 1L, 2, "SUPERVISOR"),
                new PasoFlujoDTO(3L, 1L, 3, "MANAGER")
        );
        Page<PasoFlujoDTO> page = new PageImpl<>(pasos, PageRequest.of(0, 10), pasos.size());

        when(pasoFlujoService.listarPorFlujo(eq(idFlujo), any(Pageable.class))).thenReturn(page);

        // When & Then
        mockMvc.perform(get("/api/paso-flujo/flujo/{idFlujo}", idFlujo))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content[0].idFlujo").value(1L))
                .andExpect(jsonPath("$.content[1].idFlujo").value(1L))
                .andExpect(jsonPath("$.content[2].rolAprobador").value("MANAGER"));
    }
}
