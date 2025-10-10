package org.example.apprrhh.solicitudVacaciones.adapters.in;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.apprrhh.solicitudVacaciones.application.SolicitudVacacionesService;
import org.example.apprrhh.solicitudVacaciones.application.dto.SolicitudVacacionesDTO;
import org.example.apprrhh.solicitudVacaciones.application.dto.SolicitudVacacionesRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collections;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(SolicitudVacacionesController.class)
@WithMockUser(username = "admin", roles = {"ADMIN"})
class SolicitudVacacionesControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private SolicitudVacacionesService service;
    @MockBean
    private org.example.apprrhh.LogSistema.application.LogSistemaService logSistemaService;
    @MockBean
    private org.example.apprrhh.notificacion.infrastructure.AlertingService alertingService;
    @Autowired
    private ObjectMapper objectMapper;

    private SolicitudVacacionesDTO solicitudDTO;
    private SolicitudVacacionesRequest solicitudRequest;
    private Page<SolicitudVacacionesDTO> solicitudPage;

    @BeforeEach
    void setUp() {
        solicitudDTO = new SolicitudVacacionesDTO(
                1L, 1L, LocalDate.now().plusDays(1), LocalDate.now().plusDays(5),
                4, "PENDIENTE", 1L, "2024-01-01T10:00:00"
        );

        solicitudRequest = new SolicitudVacacionesRequest(
                1L, LocalDate.now().plusDays(1), LocalDate.now().plusDays(5),
                "PENDIENTE", 1L
        );

        solicitudPage = new PageImpl<>(Collections.singletonList(solicitudDTO));
    }

    @Test
    void testCrear() throws Exception {
        when(service.crear(any(SolicitudVacacionesRequest.class))).thenReturn(solicitudDTO);

        mockMvc.perform(post("/solicitud-vacaciones")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(solicitudRequest)))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.idSolicitud").value(1))
                .andExpect(jsonPath("$.idEmpleado").value(1))
                .andExpect(jsonPath("$.diasHabiles").value(4))
                .andExpect(jsonPath("$.estado").value("PENDIENTE"));

        verify(service).crear(any(SolicitudVacacionesRequest.class));
    }

    @Test
    void testObtener() throws Exception {
        when(service.obtener(1L)).thenReturn(solicitudDTO);

        mockMvc.perform(get("/solicitud-vacaciones/1"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.idSolicitud").value(1))
                .andExpect(jsonPath("$.idEmpleado").value(1))
                .andExpect(jsonPath("$.estado").value("PENDIENTE"));

        verify(service).obtener(1L);
    }

    @Test
    void testListar() throws Exception {
        when(service.listar(any(Pageable.class))).thenReturn(solicitudPage);

        mockMvc.perform(get("/solicitud-vacaciones")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.content[0].idSolicitud").value(1))
                .andExpect(jsonPath("$.content[0].idEmpleado").value(1));

        verify(service).listar(any(Pageable.class));
    }

    @Test
    void testListarPorEmpleado() throws Exception {
        when(service.listarPorEmpleado(eq(1L), any(Pageable.class))).thenReturn(solicitudPage);

        mockMvc.perform(get("/solicitud-vacaciones/empleado/1")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.content[0].idSolicitud").value(1))
                .andExpect(jsonPath("$.content[0].idEmpleado").value(1));

        verify(service).listarPorEmpleado(eq(1L), any(Pageable.class));
    }

    @Test
    void testActualizar() throws Exception {
        when(service.actualizar(eq(1L), any(SolicitudVacacionesRequest.class))).thenReturn(solicitudDTO);

        mockMvc.perform(put("/solicitud-vacaciones/1")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(solicitudRequest)))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.idSolicitud").value(1));

        verify(service).actualizar(eq(1L), any(SolicitudVacacionesRequest.class));
    }

    @Test
    void testEliminar() throws Exception {
        doNothing().when(service).eliminar(1L);

        mockMvc.perform(delete("/solicitud-vacaciones/1")
                        .with(csrf()))
                .andExpect(status().isNoContent());

        verify(service).eliminar(1L);
    }
}
