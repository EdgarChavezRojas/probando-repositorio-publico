package org.example.apprrhh.Deduccion.adapters.in;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.apprrhh.Deduccion.application.DeduccionService;
import org.example.apprrhh.Deduccion.application.dto.DeduccionDTO;
import org.example.apprrhh.Deduccion.application.dto.DeduccionRequest;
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
import java.util.Optional;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(DeduccionController.class)
@WithMockUser(authorities = {"ROLE_USER"})
class DeduccionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private DeduccionService deduccionService;
    @MockBean
    private org.example.apprrhh.LogSistema.application.LogSistemaService logSistemaService;

    @MockBean
    private org.example.apprrhh.notificacion.infrastructure.AlertingService alertingService;
    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void testGetAll() throws Exception {
        List<DeduccionDTO> deducciones = Arrays.asList(
                new DeduccionDTO(1L, "AFP", "Previsional", 0.10, 0.0),
                new DeduccionDTO(2L, "FONASA", "Salud", 0.07, 0.0)
        );
        Page<DeduccionDTO> page = new PageImpl<>(deducciones);

        when(deduccionService.findAll(any(PageRequest.class))).thenReturn(page);

        mockMvc.perform(get("/api/deduccion")
                .param("page", "0")
                .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content[0].idDeduccion").value(1L))
                .andExpect(jsonPath("$.content[0].nombre").value("AFP"))
                .andExpect(jsonPath("$.content[1].nombre").value("FONASA"));
    }

    @Test
    void testGetById() throws Exception {
        DeduccionDTO deduccion = new DeduccionDTO(1L, "AFP", "Previsional", 0.10, 0.0);

        when(deduccionService.findById(1L)).thenReturn(Optional.of(deduccion));

        mockMvc.perform(get("/api/deduccion/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idDeduccion").value(1L))
                .andExpect(jsonPath("$.nombre").value("AFP"))
                .andExpect(jsonPath("$.tipo").value("Previsional"));
    }

    @Test
    void testGetByIdNotFound() throws Exception {
        when(deduccionService.findById(999L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/deduccion/999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void testCreate() throws Exception {
        DeduccionRequest request = new DeduccionRequest("ISAPRE", "Salud", 0.07, 0.0);
        DeduccionDTO response = new DeduccionDTO(1L, "ISAPRE", "Salud", 0.07, 0.0);

        when(deduccionService.create(any(DeduccionRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/deduccion")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.idDeduccion").value(1L))
                .andExpect(jsonPath("$.nombre").value("ISAPRE"))
                .andExpect(jsonPath("$.porcentaje").value(0.07));
    }

    @Test
    void testUpdate() throws Exception {
        DeduccionRequest request = new DeduccionRequest("AFP Actualizada", "Previsional", 0.12, 0.0);
        DeduccionDTO response = new DeduccionDTO(1L, "AFP Actualizada", "Previsional", 0.12, 0.0);

        when(deduccionService.update(eq(1L), any(DeduccionRequest.class))).thenReturn(Optional.of(response));

        mockMvc.perform(put("/api/deduccion/1")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre").value("AFP Actualizada"))
                .andExpect(jsonPath("$.porcentaje").value(0.12));
    }

    @Test
    void testUpdateNotFound() throws Exception {
        DeduccionRequest request = new DeduccionRequest("Deduccion Inexistente", "Tipo", 0.05, 0.0);

        when(deduccionService.update(eq(999L), any(DeduccionRequest.class))).thenReturn(Optional.empty());

        mockMvc.perform(put("/api/deduccion/999")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound());
    }

    @Test
    void testDelete() throws Exception {
        mockMvc.perform(delete("/api/deduccion/1")
                .with(csrf()))
                .andExpect(status().isNoContent());
    }
}
