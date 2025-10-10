package org.example.apprrhh.flujoAprobacion.adapters.in;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.apprrhh.flujoAprobacion.application.FlujoAprobacionService;
import org.example.apprrhh.flujoAprobacion.application.dto.FlujoAprobacionDTO;
import org.example.apprrhh.flujoAprobacion.application.dto.FlujoAprobacionRequest;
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

@WebMvcTest(FlujoAprobacionController.class)
class FlujoAprobacionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private FlujoAprobacionService service;
    @MockBean
    private org.example.apprrhh.LogSistema.application.LogSistemaService logSistemaService;

    @MockBean
    private org.example.apprrhh.notificacion.infrastructure.AlertingService alertingService;
    @Autowired
    private ObjectMapper objectMapper;

    private FlujoAprobacionRequest flujoRequest;
    private FlujoAprobacionDTO flujoDTO;

    @BeforeEach
    void setUp() {
        flujoRequest = new FlujoAprobacionRequest(
                "Aprobación de Vacaciones",
                "Flujo para aprobar solicitudes de vacaciones",
                true
        );

        flujoDTO = new FlujoAprobacionDTO(
                1L,
                "Aprobación de Vacaciones",
                "Flujo para aprobar solicitudes de vacaciones",
                true
        );
    }

    @Test
    @WithMockUser(roles = "USER")
    void testCreate() throws Exception {
        when(service.create(any(FlujoAprobacionRequest.class))).thenReturn(flujoDTO);

        mockMvc.perform(post("/api/flujo-aprobacion")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(flujoRequest)))
                .andExpect(status().isCreated())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.idFlujoAprobacion").value(1L))
                .andExpect(jsonPath("$.nombre").value("Aprobación de Vacaciones"))
                .andExpect(jsonPath("$.descripcion").value("Flujo para aprobar solicitudes de vacaciones"))
                .andExpect(jsonPath("$.activo").value(true));

        verify(service).create(any(FlujoAprobacionRequest.class));
    }

    @Test
    @WithMockUser(roles = "USER")
    void testListar() throws Exception {
        Pageable pageable = PageRequest.of(0, 10);
        Page<FlujoAprobacionDTO> page = new PageImpl<>(List.of(flujoDTO), pageable, 1);

        when(service.listar(any(Pageable.class))).thenReturn(page);

        mockMvc.perform(get("/api/flujo-aprobacion")
                        .with(csrf())
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content[0].idFlujoAprobacion").value(1L))
                .andExpect(jsonPath("$.content[0].nombre").value("Aprobación de Vacaciones"))
                .andExpect(jsonPath("$.totalElements").value(1));

        verify(service).listar(any(Pageable.class));
    }

    @Test
    @WithMockUser(roles = "USER")
    void testDelete() throws Exception {
        doNothing().when(service).delete(1L);

        mockMvc.perform(delete("/api/flujo-aprobacion/1")
                        .with(csrf()))
                .andExpect(status().isNoContent());

        verify(service).delete(1L);
    }

    @Test
    @WithMockUser(roles = "USER")
    void testCambiarEstado() throws Exception {
        FlujoAprobacionDTO flujoInactivo = new FlujoAprobacionDTO(
                1L,
                "Aprobación de Vacaciones",
                "Flujo para aprobar solicitudes de vacaciones",
                false
        );

        when(service.cambiarEstado(1L, false)).thenReturn(flujoInactivo);

        mockMvc.perform(patch("/api/flujo-aprobacion/1/estado")
                        .with(csrf())
                        .param("activo", "false"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.idFlujoAprobacion").value(1L))
                .andExpect(jsonPath("$.activo").value(false));

        verify(service).cambiarEstado(1L, false);
    }
}
