package org.example.apprrhh.feriado.adapters.in;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.apprrhh.feriado.application.FeriadoService;
import org.example.apprrhh.feriado.application.dto.FeriadoDTO;
import org.example.apprrhh.feriado.application.dto.FeriadoRequest;
import org.example.apprrhh.sucursal.application.dto.SucursalDTO;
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
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(FeriadoController.class)
class FeriadoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private FeriadoService feriadoService;
    @MockBean
    private org.example.apprrhh.LogSistema.application.LogSistemaService logSistemaService;

    @MockBean
    private org.example.apprrhh.notificacion.infrastructure.AlertingService alertingService;
    @Autowired
    private ObjectMapper objectMapper;

    private FeriadoRequest feriadoRequest;
    private FeriadoDTO feriadoDTO;

    @BeforeEach
    void setUp() {
        SucursalDTO sucursalDTO = new SucursalDTO(1L, "Sucursal Central", "Av. Principal 123","Buenos Aires","Argentina", true);

        feriadoRequest = new FeriadoRequest(
                "Perú",
                LocalDate.of(2024, 7, 28),
                "Día de la Independencia",
                1L
        );

        feriadoDTO = new FeriadoDTO(
                1L,
                "Perú",
                LocalDate.of(2024, 7, 28),
                "Día de la Independencia",
                sucursalDTO
        );
    }

    @Test
    @WithMockUser(roles = "USER")
    void testGetAll() throws Exception {
        Pageable pageable = PageRequest.of(0, 10);
        Page<FeriadoDTO> page = new PageImpl<>(List.of(feriadoDTO), pageable, 1);

        when(feriadoService.findAll(any(Pageable.class))).thenReturn(page);

        mockMvc.perform(get("/api/feriados")
                        .with(csrf())
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content[0].idFeriado").value(1L))
                .andExpect(jsonPath("$.content[0].pais").value("Perú"))
                .andExpect(jsonPath("$.totalElements").value(1));

        verify(feriadoService).findAll(any(Pageable.class));
    }

    @Test
    @WithMockUser(roles = "USER")
    void testGetById() throws Exception {
        when(feriadoService.findById(1L)).thenReturn(Optional.of(feriadoDTO));

        mockMvc.perform(get("/api/feriados/1")
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.idFeriado").value(1L))
                .andExpect(jsonPath("$.pais").value("Perú"))
                .andExpect(jsonPath("$.descripcion").value("Día de la Independencia"));

        verify(feriadoService).findById(1L);
    }

    @Test
    @WithMockUser(roles = "USER")
    void testGetByIdNotFound() throws Exception {
        when(feriadoService.findById(1L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/feriados/1")
                        .with(csrf()))
                .andExpect(status().isNotFound());

        verify(feriadoService).findById(1L);
    }

    @Test
    @WithMockUser(roles = "USER")
    void testCreate() throws Exception {
        when(feriadoService.create(any(FeriadoRequest.class))).thenReturn(feriadoDTO);

        mockMvc.perform(post("/api/feriados")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(feriadoRequest)))
                .andExpect(status().isCreated())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.idFeriado").value(1L))
                .andExpect(jsonPath("$.pais").value("Perú"))
                .andExpect(jsonPath("$.descripcion").value("Día de la Independencia"));

        verify(feriadoService).create(any(FeriadoRequest.class));
    }

    @Test
    @WithMockUser(roles = "USER")
    void testUpdate() throws Exception {
        when(feriadoService.update(eq(1L), any(FeriadoRequest.class))).thenReturn(Optional.of(feriadoDTO));

        mockMvc.perform(put("/api/feriados/1")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(feriadoRequest)))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.idFeriado").value(1L))
                .andExpect(jsonPath("$.pais").value("Perú"));

        verify(feriadoService).update(eq(1L), any(FeriadoRequest.class));
    }

    @Test
    @WithMockUser(roles = "USER")
    void testUpdateNotFound() throws Exception {
        when(feriadoService.update(eq(1L), any(FeriadoRequest.class))).thenReturn(Optional.empty());

        mockMvc.perform(put("/api/feriados/1")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(feriadoRequest)))
                .andExpect(status().isNotFound());

        verify(feriadoService).update(eq(1L), any(FeriadoRequest.class));
    }

    @Test
    @WithMockUser(roles = "USER")
    void testDelete() throws Exception {
        doNothing().when(feriadoService).deleteById(1L);

        mockMvc.perform(delete("/api/feriados/1")
                        .with(csrf()))
                .andExpect(status().isNoContent());

        verify(feriadoService).deleteById(1L);
    }

    @Test
    @WithMockUser(roles = "USER")
    void testGetByPais() throws Exception {
        Pageable pageable = PageRequest.of(0, 10);
        Page<FeriadoDTO> page = new PageImpl<>(List.of(feriadoDTO), pageable, 1);

        when(feriadoService.findByPais(eq("Perú"), any(Pageable.class))).thenReturn(page);

        mockMvc.perform(get("/api/feriados/pais/Perú")
                        .with(csrf())
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content[0].pais").value("Perú"))
                .andExpect(jsonPath("$.totalElements").value(1));

        verify(feriadoService).findByPais(eq("Perú"), any(Pageable.class));
    }

    @Test
    @WithMockUser(roles = "USER")
    void testGetBySucursal() throws Exception {
        Pageable pageable = PageRequest.of(0, 10);
        Page<FeriadoDTO> page = new PageImpl<>(List.of(feriadoDTO), pageable, 1);

        when(feriadoService.findBySucursalId(eq(1L), any(Pageable.class))).thenReturn(page);

        mockMvc.perform(get("/api/feriados/sucursal/1")
                        .with(csrf())
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content[0].idFeriado").value(1L))
                .andExpect(jsonPath("$.totalElements").value(1));

        verify(feriadoService).findBySucursalId(eq(1L), any(Pageable.class));
    }
}
